package com.aniatlas.aggregation;

import com.aniatlas.catalogue.SourceType;
import com.aniatlas.common.ApiException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class YoutubeUrlParserTest {

    @Test
    void parsesStandardPlaylistUrl() {
        var parsed = YoutubeUrlParser.parse("https://www.youtube.com/playlist?list=PLHovnlOmsNLiM3hiw_oR20-i6w_V4yW-1");
        assertThat(parsed.type()).isEqualTo(SourceType.PLAYLIST);
        assertThat(parsed.id()).isEqualTo("PLHovnlOmsNLiM3hiw_oR20-i6w_V4yW-1");
    }

    @Test
    void prefersPlaylistWhenWatchUrlContainsPlaylist() {
        var parsed = YoutubeUrlParser.parse("https://www.youtube.com/watch?v=HwAPLk_sQ3w&list=PLHovnlOmsNLiM3hiw_oR20-i6w_V4yW-1");
        assertThat(parsed.type()).isEqualTo(SourceType.PLAYLIST);
        assertThat(parsed.id()).isEqualTo("PLHovnlOmsNLiM3hiw_oR20-i6w_V4yW-1");
    }

    @Test
    void ignoresAutoMixPlaylistAndExtractsSingleVideo() {
        var parsed = YoutubeUrlParser.parse("https://www.youtube.com/watch?v=HwAPLk_sQ3w&list=RDHwAPLk_sQ3w");
        assertThat(parsed.type()).isEqualTo(SourceType.VIDEO);
        assertThat(parsed.id()).isEqualTo("HwAPLk_sQ3w");
    }

    @Test
    void parsesShortYoutuBeAndShortsUrls() {
        assertThat(YoutubeUrlParser.parse("https://youtu.be/vffu6FG4YP4"))
                .isEqualTo(new YoutubeUrlParser.ParsedSource(SourceType.VIDEO, "vffu6FG4YP4"));
        assertThat(YoutubeUrlParser.parse("https://youtube.com/shorts/2REkk9SCRn0"))
                .isEqualTo(new YoutubeUrlParser.ParsedSource(SourceType.VIDEO, "2REkk9SCRn0"));
    }

    @Test
    void rejectsNonYoutubeOrBlankUrls() {
        assertThatThrownBy(() -> YoutubeUrlParser.parse("https://vimeo.com/123456"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Only YouTube URLs");
        assertThatThrownBy(() -> YoutubeUrlParser.parse("   "))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void parsesIso8601Durations() {
        assertThat(YoutubeUrlParser.parseIsoDurationSeconds("PT25M24S")).isEqualTo(1524);
        assertThat(YoutubeUrlParser.parseIsoDurationSeconds("PT1H2M3S")).isEqualTo(3723);
        assertThat(YoutubeUrlParser.parseIsoDurationSeconds("PT45S")).isEqualTo(45);
        assertThat(YoutubeUrlParser.parseIsoDurationSeconds("invalid")).isZero();
    }
}
