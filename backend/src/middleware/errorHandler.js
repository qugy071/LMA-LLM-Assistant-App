function errorHandler(error, req, res, next) {
  console.error("API request failed:", {
    method: req.method,
    path: req.originalUrl,
    message: error.message
  });

  if (error.name === "ValidationError") {
    return res.status(400).json({
      error: "Validation failed.",
      details: Object.values(error.errors).map((item) => item.message)
    });
  }

  if (error.code === 11000) {
    return res.status(409).json({
      error: "Duplicate record conflict.",
      details: error.keyValue
    });
  }

  return res.status(500).json({
    error: "Database operation failed. Please try again later."
  });
}

module.exports = errorHandler;

