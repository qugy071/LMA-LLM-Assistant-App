const express = require("express");

const { normalizePlanName, SUPPORTED_PLANS } = require("../config/plans");
const UserPlan = require("../models/UserPlan");
const asyncHandler = require("../utils/asyncHandler");
const { cleanString } = require("../utils/text");

const router = express.Router();

function serializePlanStatus(planStatus) {
  return {
    userId: planStatus.userId,
    username: planStatus.username || planStatus.userId,
    email: planStatus.email || null,
    currentPlan: planStatus.currentPlan,
    purchasedAt: planStatus.purchasedAt,
    updatedAt: planStatus.updatedAt
  };
}

router.post(
  "/",
  asyncHandler(async (req, res) => {
    const userId = cleanString(req.body.userId);
    const planName = normalizePlanName(req.body.planName);
    const username = cleanString(req.body.username);
    const email = cleanString(req.body.email);

    if (!userId) {
      return res.status(400).json({ error: "Missing required field: userId." });
    }

    if (!planName) {
      return res.status(400).json({
        error: "Invalid planName.",
        supportedPlans: SUPPORTED_PLANS
      });
    }

    const update = {
      currentPlan: planName,
      purchasedAt: new Date()
    };

    if (username) {
      update.username = username;
    }

    if (email) {
      update.email = email;
    }

    const planStatus = await UserPlan.findOneAndUpdate(
      { userId },
      {
        $set: update,
        $setOnInsert: { userId }
      },
      {
        new: true,
        upsert: true,
        runValidators: true
      }
    );

    console.log(`Updated test-mode purchase plan for user ${userId}: ${planName}.`);

    return res.json({
      message: "Test-mode purchase completed.",
      planStatus: serializePlanStatus(planStatus)
    });
  })
);

module.exports = router;

