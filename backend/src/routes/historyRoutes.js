const express = require("express");

const LearningHistory = require("../models/LearningHistory");
const asyncHandler = require("../utils/asyncHandler");
const { cleanString, hasText } = require("../utils/text");

const router = express.Router();

function serializeHistoryItem(item) {
  return {
    id: item._id.toString(),
    userId: item.userId,
    question: item.question,
    llmAnswer: item.llmAnswer,
    answer: item.answer,
    selectedAnswer: item.selectedAnswer,
    correctAnswer: item.correctAnswer,
    isCorrect: item.isCorrect,
    category: item.category,
    createdAt: item.createdAt
  };
}

router.post(
  "/",
  asyncHandler(async (req, res) => {
    const userId = cleanString(req.body.userId);
    const question = cleanString(req.body.question);
    const llmAnswer = cleanString(req.body.llmAnswer);
    const answer = cleanString(req.body.answer);
    const selectedAnswer = cleanString(req.body.selectedAnswer);
    const correctAnswer = cleanString(req.body.correctAnswer);
    const category = cleanString(req.body.category) || "General";
    const isCorrect = req.body.isCorrect;

    if (!userId) {
      return res.status(400).json({ error: "Missing required field: userId." });
    }

    if (typeof isCorrect !== "undefined" && typeof isCorrect !== "boolean") {
      return res.status(400).json({ error: "isCorrect must be a boolean when provided." });
    }

    const hasHistoryData = [question, llmAnswer, answer, selectedAnswer, correctAnswer]
      .some((value) => hasText(value)) || typeof isCorrect === "boolean";

    if (!hasHistoryData) {
      return res.status(400).json({
        error: "Missing history data. Provide a question, answer, llmAnswer, selectedAnswer, correctAnswer, or isCorrect."
      });
    }

    const historyItem = await LearningHistory.create({
      userId,
      question,
      llmAnswer,
      answer,
      selectedAnswer,
      correctAnswer,
      isCorrect,
      category
    });

    console.log(`Saved learning history for user ${userId}.`);

    return res.status(201).json({
      message: "Learning history record saved.",
      history: serializeHistoryItem(historyItem)
    });
  })
);

router.get(
  "/:userId",
  asyncHandler(async (req, res) => {
    const userId = cleanString(req.params.userId);

    if (!userId) {
      return res.status(400).json({ error: "Missing required parameter: userId." });
    }

    const limit = Math.min(Number(req.query.limit) || 50, 100);
    const history = await LearningHistory.find({ userId })
      .sort({ createdAt: -1 })
      .limit(limit)
      .lean();

    return res.json({
      userId,
      count: history.length,
      history: history.map(serializeHistoryItem)
    });
  })
);

module.exports = router;

