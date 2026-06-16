import express from "express";
import dotenv from "dotenv";
import taskRouter from "./controllers/Taskcontroller.js";
import {connectdb} from "./config/db.js";

dotenv.config();
connectdb().catch(err => {
    console.error("==================================================================");
    console.error("DATABASE CONNECTION ERROR:", err.message);
    console.error("Please whitelist your public IP (103.206.105.83) in MongoDB Atlas.");
    console.error("==================================================================");
});


const app = express();

// CORS Middleware
app.use((req, res, next) => {
    res.setHeader("Access-Control-Allow-Origin", req.headers.origin || "*");
    res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    res.setHeader("Access-Control-Allow-Headers", "Content-Type, Token, Authorization");
    if (req.method === 'OPTIONS') {
        return res.sendStatus(200);
    }
    next();
});

app.use(express.json());
app.use("/task", taskRouter);

const PORT = process.env.PORT || 8002;

app.get("/", async (req, res) => {
    res.json({ code: 200, message: "started....." });
});

app.listen(PORT, async () => {
    console.log("Server running on the http://localhost:" + PORT);
});

