package com.ertag.service.api;

import com.ertag.model.TagType;
import java.util.List;
import com.ertag.model.AiConfig;
import com.ertag.model.Track;
import java.util.List;
import java.util.Map;

/**
 * Контракт для взаимодействия с ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public interface AiClient {
    Map<String, String> getAlbumTags(AiConfig config, String albumName, List<Track> tracks) throws AiClientException;
    Map<String, String> getTrackTags(AiConfig config, Track track, List<TagType> tags) throws AiClientException;
}