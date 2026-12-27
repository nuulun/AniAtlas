import { describe, expect, it, vi } from "vitest";
import { render, screen, fireEvent } from "@testing-library/react";
import { RatingWidget } from "../components/RatingWidget";
import { YouTubePlayer } from "../components/YouTubePlayer";
import { formatDuration } from "../api/client";

describe("RatingWidget", () => {
  it("renders scores 1..10 and triggers callback", () => {
    const onRate = vi.fn();
    render(<RatingWidget value={8} onRate={onRate} />);
    expect(screen.getByRole("button", { name: "8" })).toHaveAttribute("aria-pressed", "true");
    fireEvent.click(screen.getByRole("button", { name: "10" }));
    expect(onRate).toHaveBeenCalledWith(10);
  });
});

describe("YouTubePlayer", () => {
  it("embeds official YouTube iframe for available embeddable episodes", () => {
    render(
      <YouTubePlayer
        titleName="The Amazing Digital Circus"
        episode={{
          id: 1,
          number: 1,
          name: "PILOT",
          youtubeVideoId: "HwAPLk_sQ3w",
          durationSec: 1524,
          available: true,
          embeddable: true,
          thumbnailUrl: null,
          publishedAt: "2023-10-13",
        }}
      />
    );
    const iframe = screen.getByTitle("The Amazing Digital Circus — PILOT");
    expect(iframe).toHaveAttribute("src", expect.stringContaining("youtube-nocookie.com/embed/HwAPLk_sQ3w"));
  });

  it("shows fallback message when episode is unavailable", () => {
    render(
      <YouTubePlayer
        titleName="Test Series"
        episode={{
          id: 2,
          number: 2,
          name: "Removed Episode",
          youtubeVideoId: "deleted1234",
          durationSec: 0,
          available: false,
          embeddable: false,
          thumbnailUrl: null,
          publishedAt: null,
        }}
      />
    );
    expect(screen.getByText(/Episode unavailable on YouTube/i)).toBeInTheDocument();
  });
});

describe("formatDuration", () => {
  it("formats seconds cleanly", () => {
    expect(formatDuration(1524)).toBe("25m 24s");
    expect(formatDuration(3720)).toBe("1h 2m");
    expect(formatDuration(0)).toBe("—");
  });
});
