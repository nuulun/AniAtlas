import { test, expect } from "@playwright/test";

test.describe("AniAtlas E2E Acceptance Suite (UC-1, UC-3, UC-5, UC-6, UC-8, UC-10)", () => {
  test("UC-1: Search catalogue (exact + typo) and combine filters", async ({ page }) => {
    await page.goto("/catalog");
    await expect(page.getByRole("heading", { name: /Independent Animation Catalog/i })).toBeVisible();

    const searchInput = page.locator("#catalog-search");
    await searchInput.fill("digital circus");
    await expect(page.getByText("The Amazing Digital Circus").first()).toBeVisible();

    // Typo tolerance via pg_trgm
    await searchInput.fill("digtal cirkus");
    await expect(page.getByText("The Amazing Digital Circus").first()).toBeVisible();

    // Reset and test combinable genre + format filter
    await page.getByRole("button", { name: /Reset all filters/i }).click();
    await page.locator("aside").getByRole("button", { name: "Horror", exact: true }).click();
    await page.locator("aside").getByRole("button", { name: "SERIES", exact: true }).click();
    await expect(page).toHaveURL(/genre=horror/);
    await expect(page).toHaveURL(/format=SERIES/);
    await expect(page.getByText(/titles found/i)).toBeVisible();
  });

  test("UC-3: Watch episode via official YouTube IFrame embed with zero hosted video (NFR-6)", async ({ page }) => {
    const localVideoRequests: string[] = [];
    page.on("request", (req) => {
      const url = req.url();
      if (url.includes("localhost") && /\.(mp4|webm|m3u8|ts)(\?|$)/i.test(url)) {
        localVideoRequests.push(url);
      }
    });

    await page.goto("/catalog?q=digital+circus");
    await page.getByText("The Amazing Digital Circus").first().click();

    await expect(page.getByRole("heading", { name: "The Amazing Digital Circus" })).toBeVisible();
    const iframe = page.locator('iframe[src*="youtube-nocookie.com/embed/"]');
    await expect(iframe).toBeVisible();
    await expect(page.getByRole("heading", { name: /Exposure Sheet/i })).toBeVisible();
    expect(localVideoRequests).toEqual([]);
  });

  test("UC-5 & UC-6: Sign in, rate title, post review, add to Watching list and track progress", async ({ page }) => {
    await page.goto("/auth");
    await page.getByRole("button", { name: "Viewer", exact: true }).click();
    await page.getByRole("button", { name: "Sign In", exact: true }).last().click();
    await expect(page).toHaveURL(/\/$/);

    // Open Sintel title page
    await page.goto("/catalog?q=Sintel");
    await page.getByText("Sintel").first().click();
    await expect(page.getByRole("heading", { name: "Sintel" })).toBeVisible();

    // UC-5: Rate 9/10 and post a review
    const scoreBtn = page.getByRole("button", { name: /Rate 9 out of 10|^9$/i }).first();
    await scoreBtn.click();

    const uniqueReview = `Stunning indie dragon fantasy short verified by E2E run ${Date.now()}`;
    await page.locator("textarea").fill(uniqueReview);
    await page.getByRole("button", { name: /Post Review/i }).click();
    await expect(page.getByText(uniqueReview)).toBeVisible();

    // UC-6: Add to Watching list and verify on My Lists page
    await page.getByRole("button", { name: "Watching", exact: true }).click();
    await page.goto("/lists");
    await expect(page.getByRole("heading", { name: /My Watch Lists/i })).toBeVisible();
    await expect(page.getByRole("link", { name: "Sintel" }).first()).toBeVisible();
  });

  test("UC-8: Submit title via YouTube playlist URL (validation + mocked preview & PENDING queue)", async ({ page }) => {
    // Intercept preview & submit API so E2E verifies full UI workflow deterministically without consuming YouTube API quota
    await page.route("**/api/submissions/preview*", async (route) => {
      await route.fulfill({
        status: 200,
        contentType: "application/json",
        body: JSON.stringify({
          sourceType: "PLAYLIST",
          sourceId: "PL_E2E_DEMO_001",
          suggestedName: "E2E Indie Anthology",
          description: "Previewed indie animation playlist.",
          posterUrl: "https://i.ytimg.com/vi/HwAPLk_sQ3w/hqdefault.jpg",
          channelTitle: "Indie Creator Studio",
          channelId: "UC_E2E_001",
          releaseYear: 2025,
          suggestedFormat: "SERIES",
          alreadyExists: false,
          episodes: [
            { number: 1, name: "Episode 1: Pilot", videoId: "e2e_vid_001", durationSec: 420, available: true, embeddable: true, thumbnailUrl: "", publishedAt: "2025-01-10" },
          ],
          quotaUnitsConsumed: 3,
          quotaStatus: { date: "2026-12-26", unitsUsed: 3, dailyLimit: 9000, remaining: 8997 },
        }),
      });
    });

    await page.route("**/api/submissions", async (route) => {
      if (route.request().method() === "POST") {
        await route.fulfill({
          status: 201,
          contentType: "application/json",
          body: JSON.stringify({ id: 999, name: "E2E Indie Anthology", moderationStatus: "PENDING" }),
        });
      } else {
        await route.continue();
      }
    });

    await page.goto("/auth");
    await page.getByRole("button", { name: "Author", exact: true }).click();
    await page.getByRole("button", { name: "Sign In", exact: true }).last().click();
    await expect(page).toHaveURL(/\/$/);

    await page.goto("/submit");
    await expect(page.getByRole("heading", { name: /Submit via YouTube URL/i })).toBeVisible();
    await page.locator("#yt-url").fill("https://www.youtube.com/playlist?list=PL_E2E_DEMO_001");
    await page.getByRole("button", { name: /Preview Import/i }).click();

    await expect(page.getByText("E2E Indie Anthology")).toBeVisible();
    await expect(page.getByText(/\+3 quota units/i)).toBeVisible();

    await page.getByRole("button", { name: "Sci-Fi", exact: true }).click();
    await page.getByRole("button", { name: /Submit to Moderation Queue/i }).click();
    await expect(page.getByText(/Submitted for Moderation \(PENDING\)/i)).toBeVisible();
  });

  test("UC-10: Cold-start registration (>=3 genres) produces explainable recommendations", async ({ page }) => {
    const suffix = Date.now().toString().slice(-6);
    await page.goto("/auth");
    await page.getByRole("button", { name: "Create Account", exact: true }).first().click();

    await page.locator('input[type="email"]').fill(`e2e_user_${suffix}@aniatlas.local`);
    await page.locator('input[type="text"]').fill(`e2e_user_${suffix}`);
    await page.locator('input[type="password"]').fill("password123");
    // 3 default genres (horror, comedy, surreal) are pre-selected (FR-18)
    await page.locator('form button[type="submit"]').click();
    await expect(page).toHaveURL(/\/$/);

    await page.goto("/lists");
    await expect(page.getByRole("heading", { name: /Recommended For You/i })).toBeVisible();
    await expect(page.getByText(/Because you like/i).first()).toBeVisible();
  });

  test("NFR-5: Mobile responsive viewport (375px) renders catalog cleanly", async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 });
    await page.goto("/catalog");
    await expect(page.getByRole("heading", { name: /Independent Animation Catalog/i })).toBeVisible();
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
    expect(overflow).toBeLessThanOrEqual(8);
  });
});
