import {MongoClient} from "mongodb";

console.log("Connecting to MongoDB...");
const client = new MongoClient("mongodb+srv://admin:pal3yCN0sxsUufiW@kingsfall-db.0oezuqu.mongodb.net/");

try {

  await client.connect();
  console.log("Connection successful");

  var db = client.db("kingsfall-db");
  var users = db.collection("users");

} catch(err) {
  console.error("Database Error: ", err);
}


const add_lootboxes = async (username, amount) => {
  await users.updateOne({"username": username}, {"$inc": {"lootboxes": amount}});
}


export default {
  db,
  add_lootboxes
}