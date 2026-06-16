import express from 'express';

import * as taskService from '../services/taskServices.js'

const router = express.Router();

router.post("/createtask",async(req,res)=>{
    const response = await taskService.createTask(req.body,req.headers["token"]);
    res.json(response);
});

router.post("/create",async(req,res)=>{
    const response = await taskService.createTask(req.body,req.headers["token"]);
    res.json(response);
});

router.put("/updatetask/:id", async (req, res) => {
    const response = await taskService.updateTask(req.params.id, req.body, req.headers["token"]);
    res.json(response);
});

router.put("/update/:id", async (req, res) => {
    const response = await taskService.updateTask(req.params.id, req.body, req.headers["token"]);
    res.json(response);
});

router.get("/getalltasks/:page/:size", async (req, res) => {
    const response = await taskService.getAllTasks(req.params.page, req.params.size, req.headers["token"]);
    res.json(response);
});

router.get("/getall/:page/:size", async (req, res) => {
    const response = await taskService.getAllTasks(req.params.page, req.params.size, req.headers["token"]);
    res.json(response);
});

router.delete("/deletetask/:id", async (req, res) => {
    const response = await taskService.deleteTask(req.params.id, req.headers["token"]);
    res.json(response);
});

router.delete("/delete/:id", async (req, res) => {
    const response = await taskService.deleteTask(req.params.id, req.headers["token"]);
    res.json(response);
});

export default router;