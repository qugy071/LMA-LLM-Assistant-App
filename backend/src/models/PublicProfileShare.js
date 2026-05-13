const mongoose = require("mongoose");
const { SUPPORTED_PLANS } = require("../config/plans");

const publicProfileDataSchema = new mongoose.Schema(
  {
    username: {
      type: String,
      required: true,
      trim: true
    },
    totalQuestions: {
      type: Number,
      default: 0,
      min: 0
    },
    correctlyAnswered: {
      type: Number,
      default: 0,
      min: 0
    },
    incorrectAnswers: {
      type: Number,
      default: 0,
      min: 0
    },
    learningProgress: {
      type: Number,
      default: 0,
      min: 0,
      max: 100
    },
    streak: {
      type: Number,
      default: 0,
      min: 0
    },
    currentPlan: {
      type: String,
      enum: SUPPORTED_PLANS,
      default: "Starter"
    },
    lastUpdatedAt: {
      type: Date,
      default: Date.now
    }
  },
  {
    _id: false
  }
);

const publicProfileShareSchema = new mongoose.Schema(
  {
    userId: {
      type: String,
      required: [true, "userId is required."],
      trim: true,
      unique: true,
      index: true
    },
    shareToken: {
      type: String,
      required: true,
      unique: true,
      index: true
    },
    publicProfileUrl: {
      type: String,
      required: true,
      trim: true
    },
    publicProfileData: {
      type: publicProfileDataSchema,
      required: true
    }
  },
  {
    timestamps: true
  }
);

module.exports = mongoose.model("PublicProfileShare", publicProfileShareSchema);

