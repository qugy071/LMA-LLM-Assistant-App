const LearningHistory = require("../models/LearningHistory");
const UserPlan = require("../models/UserPlan");
const { cleanString } = require("./text");

function serializeDateKey(date) {
  return date.toISOString().slice(0, 10);
}

function calculateStreak(historyItems) {
  if (!historyItems.length) {
    return 0;
  }

  const activeDays = new Set(
    historyItems.map((item) => serializeDateKey(new Date(item.createdAt)))
  );

  const sortedDays = Array.from(activeDays).sort().reverse();
  let cursor = new Date(`${sortedDays[0]}T00:00:00.000Z`);
  let streak = 0;

  while (activeDays.has(serializeDateKey(cursor))) {
    streak += 1;
    cursor.setUTCDate(cursor.getUTCDate() - 1);
  }

  return streak;
}

async function buildProfileStats(userId, overrides = {}) {
  const normalizedUserId = cleanString(userId);
  const [plan, historyItems, correctlyAnswered, incorrectAnswers] = await Promise.all([
    UserPlan.findOne({ userId: normalizedUserId }).lean(),
    LearningHistory.find({ userId: normalizedUserId })
      .select("question selectedAnswer isCorrect createdAt")
      .sort({ createdAt: -1 })
      .lean(),
    LearningHistory.countDocuments({ userId: normalizedUserId, isCorrect: true }),
    LearningHistory.countDocuments({ userId: normalizedUserId, isCorrect: false })
  ]);

  const questionLikeItems = historyItems.filter((item) => {
    return Boolean(item.question) || Boolean(item.selectedAnswer) || typeof item.isCorrect === "boolean";
  });

  const totalQuestions = questionLikeItems.length;
  const learningProgress = totalQuestions === 0
    ? 0
    : Math.round((correctlyAnswered / totalQuestions) * 100);

  return {
    userId: normalizedUserId,
    username: cleanString(overrides.username) || cleanString(plan?.username) || normalizedUserId,
    email: cleanString(plan?.email) || null,
    totalQuestions,
    correctlyAnswered,
    incorrectAnswers,
    totalInteractions: historyItems.length,
    learningProgress,
    streak: calculateStreak(historyItems),
    currentPlan: plan?.currentPlan || "Starter"
  };
}

function toPublicProfileData(profileStats) {
  return {
    username: profileStats.username,
    totalQuestions: profileStats.totalQuestions,
    correctlyAnswered: profileStats.correctlyAnswered,
    incorrectAnswers: profileStats.incorrectAnswers,
    learningProgress: profileStats.learningProgress,
    streak: profileStats.streak,
    currentPlan: profileStats.currentPlan,
    lastUpdatedAt: new Date()
  };
}

module.exports = {
  buildProfileStats,
  toPublicProfileData
};

