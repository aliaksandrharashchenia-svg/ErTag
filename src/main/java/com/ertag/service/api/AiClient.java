package com.ertag.service.api;

import com.ertag.model.AiConfig;
import com.ertag.model.TagType;
import com.ertag.model.Track;

import java.util.List;
import java.util.Map;

/**
 * Контракт для взаимодействия с ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public interface AiClient {

    /**
     * Запрашивает общие теги для всего альбома.
     *
     * @param config    конфигурация подключения
     * @param albumName название альбома
     * @param tracks    список треков в альбоме
     * @return карта, где ключ - имя тега, а значение - текст
     */
    Map<String, String> getAlbumTags(AiConfig config, String albumName, List<Track> tracks) throws AiClientException;

    /**
     * Запрашивает теги для группы треков (батчем).
     *
     * @param config конфигурация подключения
     * @param tracks список треков
     * @param tags   список тегов для заполнения
     * @return Map, где ключ - название трека, значение - Map с тегами
     */
    Map<String, Map<String, String>> getTrackTagsBatch(AiConfig config, List<Track> tracks, List<TagType> tags) throws AiClientException;
}