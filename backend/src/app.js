require("dotenv").config();

const cors = require("cors");
const express = require("express");
const morgan = require("morgan");

const errorHandler = require("./middleware/errorHandler");
const historyRoutes = require("./routes/historyRoutes");
const profileRoutes = require("./routes/profileRoutes");
const purchaseRoutes = require("./routes/purchaseRoutes");
const shareProfileRoutes = require("./routes/shareProfileRoutes");

const app = express();

app.use(cors({ origin: process.env.CORS_ORIGIN || "*" }));
app.use(express.json({ limit: "1mb" }));
app.use(morgan("dev"));

app.get("/api/health", (req, res) => {
  res.json({
    status: "ok",
    service: "SIT305 Task 10.1 Learning Assistant API"
  });
});

app.use("/api/history", historyRoutes);
app.use("/api/profile", profileRoutes);
app.use("/api/purchase", purchaseRoutes);
app.use("/api", shareProfileRoutes);

app.use((req, res) => {
  res.status(404).json({
    error: "Route not found."
  });
});

app.use(errorHandler);

module.exports = app;

