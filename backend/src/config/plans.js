const SUPPORTED_PLANS = ["Starter", "Intermediate", "Advanced"];

function normalizePlanName(planName) {
  if (typeof planName !== "string") {
    return "";
  }

  const trimmedPlan = planName.trim();
  return SUPPORTED_PLANS.find((plan) => plan.toLowerCase() === trimmedPlan.toLowerCase()) || "";
}

module.exports = {
  SUPPORTED_PLANS,
  normalizePlanName
};

