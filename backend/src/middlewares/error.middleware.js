function errorMiddleware(err, req, res, next) {
  const statusCode = err.statusCode || 500;

  // Log unexpected errors during development
  if (statusCode >= 500) {
    console.error("Server Error:", err);
  }

  res.status(statusCode).json({
    success: false,
    message: statusCode === 500 ? "Internal server error" : err.message,
  });
}

module.exports = errorMiddleware;
