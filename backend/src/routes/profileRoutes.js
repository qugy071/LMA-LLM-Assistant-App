const express = require("express");

const asyncHandler = require("../utils/asyncHandler");
const { buildProfileStats } = require("../utils/profileStats");
const { cleanString } = require("../utils/text");

const router = express.Router();

router.get(
  "/:userId",
  asyncHandler(async (req, res) => {
    const userId = cleanString(req.params.userId);

    if (!userId) {
      return res.status(400).json({ error: "Missing required parameter: userId." });
    }

    const profile = await buildProfileStats(userId);

    return res.json({
      profile
    });
  })
);

module.exports = router;

