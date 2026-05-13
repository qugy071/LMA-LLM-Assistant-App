const app = require("./src/app");
const connectDatabase = require("./src/config/database");

const port = process.env.PORT || 3000;

connectDatabase()
  .then(() => {
    app.listen(port, () => {
      console.log(`SIT305 Task 10.1 backend is running on port ${port}`);
      console.log(`Public profile base URL: ${process.env.PUBLIC_BASE_URL || `http://localhost:${port}`}`);
    });
  })
  .catch((error) => {
    console.error("Backend startup failed:", error.message);
    process.exit(1);
  });
