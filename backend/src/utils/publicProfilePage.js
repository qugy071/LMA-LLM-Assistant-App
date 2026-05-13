function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function clampProgress(value) {
  const numberValue = Number(value) || 0;
  return Math.max(0, Math.min(100, numberValue));
}

function renderPublicProfilePage(publicProfileData) {
  const username = escapeHtml(publicProfileData.username || "Student");
  const currentPlan = escapeHtml(publicProfileData.currentPlan || "Starter");
  const totalQuestions = Number(publicProfileData.totalQuestions) || 0;
  const correctlyAnswered = Number(publicProfileData.correctlyAnswered) || 0;
  const incorrectAnswers = Number(publicProfileData.incorrectAnswers) || 0;
  const streak = Number(publicProfileData.streak) || 0;
  const learningProgress = clampProgress(publicProfileData.learningProgress);
  const lastUpdatedAt = publicProfileData.lastUpdatedAt
    ? new Date(publicProfileData.lastUpdatedAt).toLocaleString("en-AU", {
        dateStyle: "medium",
        timeStyle: "short"
      })
    : "Recently";

  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${username} - Public Learning Profile</title>
  <style>
    :root {
      --brand: #2f6bff;
      --brand-dark: #1b4fd6;
      --mint: #4cc9a6;
      --gold: #ffb84d;
      --ink: #1d2740;
      --muted: #5e6a85;
      --line: #d8e1f5;
      --surface: #fffdfb;
      --blue-soft: #eaf1ff;
      --green-soft: #eafbf4;
      --red-soft: #fff1ef;
      --gold-soft: #fff7e7;
    }

    * {
      box-sizing: border-box;
    }

    body {
      margin: 0;
      min-height: 100vh;
      font-family: Inter, Roboto, Arial, sans-serif;
      color: var(--ink);
      background: linear-gradient(150deg, #eef5ff 0%, #f7fbf4 45%, #fff7e7 100%);
    }

    main {
      width: min(940px, 100%);
      margin: 0 auto;
      padding: 28px 18px 36px;
    }

    .profile-panel {
      overflow: hidden;
      border: 1px solid rgba(216, 225, 245, 0.95);
      border-radius: 24px;
      background: rgba(255, 253, 251, 0.94);
      box-shadow: 0 18px 46px rgba(29, 39, 64, 0.12);
    }

    .header {
      padding: 28px 24px;
      color: #fff;
      background: linear-gradient(135deg, var(--brand) 0%, var(--mint) 100%);
    }

    .eyebrow {
      display: inline-flex;
      align-items: center;
      border-radius: 999px;
      padding: 7px 12px;
      background: rgba(255, 255, 255, 0.2);
      font-size: 13px;
      font-weight: 700;
    }

    h1 {
      margin: 18px 0 8px;
      font-size: clamp(30px, 9vw, 52px);
      line-height: 1.02;
      letter-spacing: 0;
    }

    .subtitle {
      max-width: 620px;
      margin: 0;
      color: rgba(255, 255, 255, 0.88);
      font-size: 16px;
      line-height: 1.55;
    }

    .content {
      padding: 24px;
    }

    .plan-row {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 22px;
    }

    .pill {
      display: inline-flex;
      align-items: center;
      min-height: 36px;
      border-radius: 999px;
      padding: 8px 14px;
      background: var(--blue-soft);
      color: var(--brand-dark);
      font-weight: 800;
      font-size: 14px;
    }

    .updated {
      color: var(--muted);
      font-size: 13px;
      font-weight: 700;
    }

    .stats {
      display: grid;
      grid-template-columns: repeat(4, minmax(0, 1fr));
      gap: 14px;
    }

    .stat {
      min-height: 118px;
      border: 1px solid var(--line);
      border-radius: 18px;
      padding: 18px;
    }

    .stat:nth-child(1) { background: var(--blue-soft); }
    .stat:nth-child(2) { background: var(--green-soft); }
    .stat:nth-child(3) { background: var(--red-soft); }
    .stat:nth-child(4) { background: var(--gold-soft); }

    .stat-value {
      font-size: 34px;
      font-weight: 900;
      line-height: 1;
    }

    .stat-label {
      margin-top: 10px;
      color: var(--muted);
      font-size: 13px;
      font-weight: 800;
      line-height: 1.35;
    }

    .progress-section {
      margin-top: 24px;
      border: 1px solid var(--line);
      border-radius: 18px;
      padding: 18px;
      background: #fff;
    }

    .progress-top {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      font-weight: 900;
    }

    .bar {
      overflow: hidden;
      height: 14px;
      margin-top: 14px;
      border-radius: 999px;
      background: #edf2ff;
    }

    .bar-fill {
      width: ${learningProgress}%;
      height: 100%;
      border-radius: inherit;
      background: linear-gradient(90deg, var(--brand) 0%, var(--mint) 100%);
    }

    .privacy-note {
      margin-top: 20px;
      border-left: 4px solid var(--mint);
      border-radius: 14px;
      padding: 14px 16px;
      background: #f7fffb;
      color: var(--muted);
      font-size: 14px;
      line-height: 1.5;
    }

    @media (max-width: 720px) {
      main {
        padding: 14px 10px 24px;
      }

      .header,
      .content {
        padding: 22px 18px;
      }

      .stats {
        grid-template-columns: repeat(2, minmax(0, 1fr));
      }
    }
  </style>
</head>
<body>
  <main>
    <section class="profile-panel">
      <header class="header">
        <span class="eyebrow">Learning Assistant Public Profile</span>
        <h1>${username}</h1>
        <p class="subtitle">A safe public snapshot of learning progress generated by the SIT305 Task 10.1 backend.</p>
      </header>

      <section class="content">
        <div class="plan-row">
          <span class="pill">Current plan: ${currentPlan}</span>
          <span class="updated">Updated: ${escapeHtml(lastUpdatedAt)}</span>
        </div>

        <div class="stats" aria-label="Learning statistics">
          <div class="stat">
            <div class="stat-value">${totalQuestions}</div>
            <div class="stat-label">Total Questions</div>
          </div>
          <div class="stat">
            <div class="stat-value">${correctlyAnswered}</div>
            <div class="stat-label">Correctly Answered</div>
          </div>
          <div class="stat">
            <div class="stat-value">${incorrectAnswers}</div>
            <div class="stat-label">Incorrect Answers</div>
          </div>
          <div class="stat">
            <div class="stat-value">${streak}</div>
            <div class="stat-label">Learning Streak</div>
          </div>
        </div>

        <div class="progress-section">
          <div class="progress-top">
            <span>Learning Progress</span>
            <span>${learningProgress}%</span>
          </div>
          <div class="bar" aria-hidden="true">
            <div class="bar-fill"></div>
          </div>
        </div>

        <p class="privacy-note">This page only displays non-sensitive public profile statistics. It does not expose email, phone number, password, database IDs, private tokens, or full account records.</p>
      </section>
    </section>
  </main>
</body>
</html>`;
}

module.exports = {
  renderPublicProfilePage
};

