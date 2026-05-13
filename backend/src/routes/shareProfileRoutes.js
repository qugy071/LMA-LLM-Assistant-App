const crypto = require("crypto");
const express = require("express");

const PublicProfileShare = require("../models/PublicProfileShare");
const UserPlan = require("../models/UserPlan");
const asyncHandler = require("../utils/asyncHandler");
const { buildProfileStats, toPublicProfileData } = require("../utils/profileStats");
const { renderPublicProfilePage } = require("../utils/publicProfilePage");
const { cleanString } = require("../utils/text");

const router = express.Router();

function createShareToken() {
  return crypto.randomBytes(16).toString("hex");
}

function getPublicBaseUrl() {
  const fallbackUrl = `http://localhost:${process.env.PORT || 3000}`;
  return (process.env.PUBLIC_BASE_URL || fallbackUrl).replace(/\/$/, "");
}

function buildPublicProfileUrl(shareToken) {
  return `${getPublicBaseUrl()}/api/public-profile/${shareToken}`;
}

function shouldReturnJson(req) {
  const format = cleanString(req.query.format).toLowerCase();
  const acceptHeader = cleanString(req.headers.accept).toLowerCase();

  return format === "json" || acceptHeader.includes("application/json");
}

async function generateUniqueShareToken() {
  for (let attempt = 0; attempt < 5; attempt += 1) {
    const shareToken = createShareToken();
    const existingRecord = await PublicProfileShare.exists({ shareToken });

    if (!existingRecord) {
      return shareToken;
    }
  }

  throw new Error("Unable to generate a unique share token.");
}

router.post(
  "/share-profile",
  asyncHandler(async (req, res) => {
    const userId = cleanString(req.body.userId);
    const username = cleanString(req.body.username);

    if (!userId) {
      return res.status(400).json({ error: "Missing required field: userId." });
    }

    if (username) {
      await UserPlan.findOneAndUpdate(
        { userId },
        {
          $set: { username },
          $setOnInsert: { userId, currentPlan: "Starter" }
        },
        {
          new: true,
          upsert: true,
          runValidators: true
        }
      );
    }

    const profileStats = await buildProfileStats(userId, { username });
    const publicProfileData = toPublicProfileData(profileStats);
    let shareRecord = await PublicProfileShare.findOne({ userId });
    let statusCode = 200;

    if (!shareRecord) {
      const shareToken = await generateUniqueShareToken();
      shareRecord = new PublicProfileShare({
        userId,
        shareToken,
        publicProfileUrl: buildPublicProfileUrl(shareToken),
        publicProfileData
      });
      statusCode = 201;
    } else {
      shareRecord.publicProfileUrl = buildPublicProfileUrl(shareRecord.shareToken);
      shareRecord.publicProfileData = publicProfileData;
    }

    await shareRecord.save();
    console.log(`Prepared public profile share link for user ${userId}.`);

    return res.status(statusCode).json({
      shareToken: shareRecord.shareToken,
      publicProfileUrl: shareRecord.publicProfileUrl,
      publicProfileData: shareRecord.publicProfileData
    });
  })
);

router.get(
  "/public-profile/:shareToken",
  asyncHandler(async (req, res) => {
    const shareToken = cleanString(req.params.shareToken);

    if (!shareToken) {
      return res.status(400).json({ error: "Missing required parameter: shareToken." });
    }

    const shareRecord = await PublicProfileShare.findOne({ shareToken })
      .select("publicProfileData -_id")
      .lean();

    if (!shareRecord) {
      return res.status(404).json({ error: "Invalid shareToken." });
    }

    if (shouldReturnJson(req)) {
      return res.json({
        publicProfileData: shareRecord.publicProfileData
      });
    }

    return res
      .type("html")
      .send(renderPublicProfilePage(shareRecord.publicProfileData));
  })
);

module.exports = router;
