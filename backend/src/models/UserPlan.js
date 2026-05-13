const mongoose = require("mongoose");
const { SUPPORTED_PLANS } = require("../config/plans");

const userPlanSchema = new mongoose.Schema(
  {
    userId: {
      type: String,
      required: [true, "userId is required."],
      trim: true,
      unique: true,
      index: true
    },
    username: {
      type: String,
      trim: true,
      default: ""
    },
    email: {
      type: String,
      trim: true,
      default: ""
    },
    currentPlan: {
      type: String,
      enum: SUPPORTED_PLANS,
      default: "Starter"
    },
    purchasedAt: {
      type: Date,
      default: null
    }
  },
  {
    timestamps: true
  }
);

module.exports = mongoose.model("UserPlan", userPlanSchema);

