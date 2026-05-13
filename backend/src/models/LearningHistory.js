const mongoose = require("mongoose");

const learningHistorySchema = new mongoose.Schema(
  {
    userId: {
      type: String,
      required: [true, "userId is required."],
      trim: true,
      index: true
    },
    question: {
      type: String,
      trim: true,
      default: ""
    },
    llmAnswer: {
      type: String,
      trim: true,
      default: ""
    },
    answer: {
      type: String,
      trim: true,
      default: ""
    },
    selectedAnswer: {
      type: String,
      trim: true,
      default: ""
    },
    correctAnswer: {
      type: String,
      trim: true,
      default: ""
    },
    isCorrect: {
      type: Boolean,
      default: undefined
    },
    category: {
      type: String,
      trim: true,
      default: "General",
      index: true
    }
  },
  {
    timestamps: {
      createdAt: true,
      updatedAt: false
    }
  }
);

learningHistorySchema.index({ userId: 1, createdAt: -1 });

module.exports = mongoose.model("LearningHistory", learningHistorySchema);

