package com.ertag.service.api;

import com.ertag.model.AiConfig;
import com.ertag.model.TagType;
import com.ertag.model.Track;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Заглушка для имитации ответов от ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class MockAiClient implements AiClient {

    @Override
    public Map<String, String> getAlbumTags(AiConfig config, String albumName, List<Track> tracks) throws AiClientException {
        Map<String, String> tags = new HashMap<>();
        if (albumName.equalsIgnoreCase("Arrival")) {
            tags.put("ORGANIZATION", "Polar Music");
            tags.put("LABELNO", "POLS 272");
            tags.put("COPYRIGHT", "℗ 1976 Polar Music International AB");
            tags.put("COMMENT", "История альбома Arrival: выпущен в 1976 году...");
        }
        return tags;
    }

    @Override
    public Map<String, String> getTrackTags(AiConfig config, Track track, List<TagType> tags) throws AiClientException {
        Map<String, String> result = new HashMap<>();
        if (track.getTitle().equalsIgnoreCase("Dancing Queen")) {
            if (tags.contains(TagType.COMPOSER)) result.put("COMPOSER", "Benny Andersson, Björn Ulvaeus, Stig Anderson");
            if (tags.contains(TagType.LYRICIST)) result.put("LYRICIST", "Stig Anderson");
            if (tags.contains(TagType.LYRICS)) result.put("LYRICS", "You can dance, you can jive...");
        }
        return result;
    }
}