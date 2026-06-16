import jwt from "jsonwebtoken";

const SECRET_KEY = "mysecretkeymysecretkeymysecretkey123456";

// Generate a token with claims matching the Spring Boot JWTService
const payload = {
    sub: "admin@example.com", // subject (email)
    crid: 1,                 // user ID
    role: 1                  // user role (e.g. Admin/User)
};

// Generate token (expires in 24 hours)
const token = jwt.sign(payload, SECRET_KEY, { expiresIn: "24h" });

console.log("==================================================================");
console.log("GENERATED JWT TOKEN:");
console.log("==================================================================");
console.log(token);
console.log("==================================================================");
console.log("To use this token for testing:");
console.log("1. Open your browser DevTools (F12) -> Application -> Local Storage");
console.log("2. Under http://localhost:5173, add a new item:");
console.log("   - Key: token");
console.log("   - Value: (Paste the token printed above)");
console.log("3. Refresh the page to bypass the login screen and load the Home screen.");
console.log("==================================================================");
