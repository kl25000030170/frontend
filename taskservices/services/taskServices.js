import Tasks from "../models/Tasks.js";
import jwt from "jsonwebtoken";
import dotenv from "dotenv";
import mongoose from "mongoose";

dotenv.config();

const SECRET_KEY = process.env.SECRET_KEY;

// In-memory fallback database for when MongoDB is disconnected/unreachable
const mockTasks = [];

export async function createTask(data, token) {
    let response;
    try {
        const payload = jwt.verify(token, SECRET_KEY);
        data.createdby = payload.crid || payload.id || payload.userId || 1;
        
        if (mongoose.connection.readyState === 1) {
            await Tasks.create(data);
        } else {
            console.log("MongoDB offline. Saving task to in-memory store.");
            const newTask = {
                _id: new mongoose.Types.ObjectId().toString(),
                title: data.title,
                description: data.description,
                assignedto: Number(data.assignedto),
                priority: Number(data.priority),
                deadline: data.deadline,
                status: Number(data.status),
                createdby: Number(data.createdby),
                createdat: new Date().toISOString(),
                updatedat: new Date().toISOString()
            };
            mockTasks.push(newTask);
        }
        response = { code: 200, message: "New task created" };
    } catch(e) {
        response = { code: 500, message: e.message };
    }
    return response;
}

export async function updateTask(id, data, token) {
    let response;
    try {
        jwt.verify(token, SECRET_KEY);
        
        if (mongoose.connection.readyState === 1) {
            await Tasks.findByIdAndUpdate(id, {
                title: data.title,
                description: data.description,
                assignedto: data.assignedto,
                priority: data.priority,
                deadline: data.deadline,
                status: data.status
            });
        } else {
            console.log("MongoDB offline. Updating task in-memory store.");
            const taskIndex = mockTasks.findIndex(t => t._id === id);
            if (taskIndex !== -1) {
                mockTasks[taskIndex] = {
                    ...mockTasks[taskIndex],
                    title: data.title,
                    description: data.description,
                    assignedto: Number(data.assignedto),
                    priority: Number(data.priority),
                    deadline: data.deadline,
                    status: Number(data.status),
                    updatedat: new Date().toISOString()
                };
            }
        }
        response = { code: 200, message: "Task updated successfully" };
    } catch(e) {
        response = { code: 500, message: e.message };
    }
    return response;
}

export async function getAllTasks(page, size, token) {
    let response;
    try {
        jwt.verify(token, SECRET_KEY);
        
        if (mongoose.connection.readyState === 1) {
            const skip = (page - 1) * size;
            const total = await Tasks.countDocuments();
            const tasks = await Tasks.find().skip(skip).limit(Number(size)).sort({ createdat: -1 });
            response = {
                code: 200,
                tasks: tasks,
                totalpages: Math.ceil(total / size) || 1,
                page: Number(page),
                size: Number(size)
            };
        } else {
            console.log("MongoDB offline. Retrieving tasks from in-memory store.");
            const skip = (page - 1) * size;
            const sortedTasks = [...mockTasks].sort((a, b) => new Date(b.createdat) - new Date(a.createdat));
            const tasks = sortedTasks.slice(skip, skip + Number(size));
            response = {
                code: 200,
                tasks: tasks,
                totalpages: Math.ceil(mockTasks.length / size) || 1,
                page: Number(page),
                size: Number(size)
            };
        }
    } catch(e) {
        response = { code: 500, message: e.message };
    }
    return response;
}

export async function deleteTask(id, token) {
    let response;
    try {
        jwt.verify(token, SECRET_KEY);
        
        if (mongoose.connection.readyState === 1) {
            await Tasks.findByIdAndDelete(id);
        } else {
            console.log("MongoDB offline. Deleting task from in-memory store.");
            const taskIndex = mockTasks.findIndex(t => t._id === id);
            if (taskIndex !== -1) {
                mockTasks.splice(taskIndex, 1);
            }
        }
        response = { code: 200, message: "Task deleted successfully" };
    } catch(e) {
        response = { code: 500, message: e.message };
    }
    return response;
}