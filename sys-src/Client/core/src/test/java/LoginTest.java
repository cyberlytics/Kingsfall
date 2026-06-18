import org.json.JSONObject;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import site.kingsfall.ui.LoginScreen;

public class LoginTest {

    @Test
    void testPasswordsMatch() {
        assertTrue(LoginScreen.passwordsMatch("abc","abc"));
    }

    @Test
    void testPasswordsDontMatch() {
        assertFalse(LoginScreen.passwordsMatch("xyz","yxz"));
    }
    
    @Test
    void testWrongLogin(){
        JSONObject json =
        new JSONObject(
            "{\"data\":{\"successful\":false,\"error\":\"Wrong Password\"}}");
        assertEquals(LoginScreen.getMsg(json), "Wrong Password");
    }

   @Test
    void testRightLogin(){

        JSONObject json =
        new JSONObject("{\"data\":{\"successful\":true}}");
        assertEquals(LoginScreen.getMsg(json), String.valueOf(true));
    }
    
    @Test
    void testCreatLoginMsg() {

    JSONObject msg =LoginScreen.creatLoginMsg("Stemple","123456789");

    assertEquals("login",msg.getString("action"));

    assertEquals("Stemple",msg.getJSONObject("data").getString("username"));

    assertEquals("123456789",msg.getJSONObject("data").getString("password"));
}

    @Test
    void testCreatRegisterMsg() {

    JSONObject msg =LoginScreen.creatRegisterMsg("Karsten","1234");

    assertEquals("register",msg.getString("action"));

    assertEquals("Karsten",msg.getJSONObject("data").getString("username"));

    assertEquals("1234",msg.getJSONObject("data").getString("password"));

    assertEquals(true,msg.getJSONObject("data").getBoolean("register"));
}
    
}
