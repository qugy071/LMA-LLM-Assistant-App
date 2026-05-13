function cleanString(value) {
  if (typeof value !== "string") {
    return "";
  }

  return value.trim();
}

function hasText(value) {
  return cleanString(value).length > 0;
}

module.exports = {
  cleanString,
  hasText
};

