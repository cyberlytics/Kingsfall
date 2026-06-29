import express from "express";
import cors from "cors";
import "dotenv/config";
import {
    ApiError,
    CheckoutPaymentIntent,
    Client,
    Environment,
    LogLevel,
    OrdersController,
    PaymentsController,
    PaypalExperienceLandingPage,
    PaypalExperienceUserAction,
    ShippingPreference,
} from "@paypal/paypal-server-sdk";
import bodyParser from "body-parser";

import database from "./database.js";
const orders = database.db.collection("orders")

process.on('unhandledRejection', (reason) => {
    console.error('UNHANDLED REJECTION:', reason);
});

const app = express();
app.use(cors());
app.use(bodyParser.json());

const {
    PAYPAL_CLIENT_ID,
    PAYPAL_CLIENT_SECRET,
    PAYPAL_SANDBOX_ID,
    PAYPAL_SANDBOX_SECRET,
    PAYPAL_MODE,
    PORT = 8080,
} = process.env;

const client = new Client({
    clientCredentialsAuthCredentials: {
        oAuthClientId: PAYPAL_MODE == 0 ? PAYPAL_CLIENT_ID : PAYPAL_SANDBOX_ID,
        oAuthClientSecret: PAYPAL_MODE == 0 ? PAYPAL_CLIENT_SECRET : PAYPAL_SANDBOX_SECRET,
    },
    timeout: 0,
    environment: PAYPAL_MODE == 0 ? Environment.Production : Environment.Sandbox,
    logging: {
        logLevel: LogLevel.Info,
        logRequest: { logBody: true },
        logResponse: { logHeaders: true },
    },
});

const ordersController = new OrdersController(client);
const paymentsController = new PaymentsController(client);


/**
 * Create an order to start the transaction.
 * @see https://developer.paypal.com/docs/api/orders/v2/#orders_create
 */
const createOrder = async (cart, username) => {
   const quantity = parseInt(cart[0].quantity)
   const itemPrice = 1
   const total = (parseInt(quantity) * parseFloat(itemPrice)).toFixed(2)

   const collect = {
        body: {
            intent: "CAPTURE",
            purchaseUnits: [
                {
                    amount: {
                        currencyCode: "EUR",
                        value: total,
                        breakdown: {
                            itemTotal: {
                                currencyCode: "EUR",
                                value: total,
                            },
                        },
                    },
                    // lookup item details in `cart` from database
                    items: [
                        {
                            name: "Lootbox",
                            unitAmount: {
                                currencyCode: "EUR",
                                value: String(itemPrice),
                            },
                            quantity: String(quantity),
                            description: "Super Fresh Lootbox",
                            sku: "lb1",
                        },
                    ],
                },
            ],
        },
        prefer: "return=minimal",
    };


    try {
        const { body, ...httpResponse } = await ordersController.ordersCreate(
            collect
        );

        const jsonResponse = typeof body === "string" ? JSON.parse(body) : body;
        const orderID = jsonResponse.id;

        await orders.insertOne({
            username,
            orderID,
            quantity,
            state: "pending"
        });

        return {
            jsonResponse,
            httpStatusCode: httpResponse.statusCode,
        };
    } catch (error) {
        if (error instanceof ApiError) {
            throw error;
        }
        throw error;
    }
};

// createOrder route
app.post("/api/orders", async (req, res) => {
    try {
        const { cart, user } = req.body;
        const { jsonResponse, httpStatusCode } = await createOrder(cart, user);
        res.status(httpStatusCode).json(jsonResponse);
    } catch (error) {
        console.error("Failed to create order:", error);
        res.status(500).json({ error: "Failed to create order." });
    }
});


/**
 * Capture payment for the created order to complete the transaction.
 * @see https://developer.paypal.com/docs/api/orders/v2/#orders_capture
 */
const captureOrder = async (orderID) => {
    const collect = {
        id: orderID,
        prefer: "return=minimal",
    };

    try {
        const { body, ...httpResponse } = await ordersController.ordersCapture(
            collect
        );

        const jsonResponse = typeof body === "string" ? JSON.parse(body) : body;

        const orderID = jsonResponse.id;
        const status = jsonResponse.status;
        const payer = structuredClone(jsonResponse.payer);
        delete payer.payer_id;

        if (status === "COMPLETED") {
            const result = await orders.findOne({orderID});

            if (result.state === "pending") {
                console.log(result.username + " paid for " + result.quantity + " lootboxes")
                orders.updateOne({orderID}, {"$set": {payer, state: "paid"}});
                database.add_lootboxes(result.username, result.quantity);
            }
        }

        return {
            jsonResponse,
            httpStatusCode: httpResponse.statusCode,
        };
    } catch (error) {
        if (error instanceof ApiError) {
            throw new Error(error.message);
        }
        throw error;
    }
};

// captureOrder route
app.post("/api/orders/:orderID/capture", async (req, res) => {
    try {
        const { orderID } = req.params;
        const { jsonResponse, httpStatusCode } = await captureOrder(orderID);
        res.status(httpStatusCode).json(jsonResponse);
    } catch (error) {
        console.error("Failed to capture order:", error);
        res.status(500).json({ error: "Failed to capture order." });
    }
});


app.listen(PORT, '0.0.0.0', () => {
    console.log(`Node server listening at http://localhost:${PORT}/`);
});
