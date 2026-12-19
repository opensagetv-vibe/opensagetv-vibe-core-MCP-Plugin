package org.opensagetv.vibe.coremcp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Bounded current-guide inspection and only this bridge's explicit test recordings. */
final class GuideRecordingCommissioner {
    private final SetupCommissioner.Api api;
    private final Map<String, Job> jobs = new LinkedHashMap<>();
    private final Map<String, Map<String, Object>> refreshes = new LinkedHashMap<>();
    private static final class Job {
        final String id = UUID.randomUUID().toString().replace("-", "");
        final Object airing; final int airingId; boolean submitted, stopSubmitted;
        Job(Object airing, int id) { this.airing = airing; airingId = id; }
    }
    GuideRecordingCommissioner(SetupCommissioner.Api api) { this.api = api; }

    Map<String, Object> guide(int offset, int limit) {
        if (offset < 0 || offset > 10000 || limit < 1 || limit > 50)
            throw new IllegalArgumentException("Guide page offset0..10000/limit1..50 required");
        Object[] channels = array(api.call("GetAllChannels"), 10000);
        long now = System.currentTimeMillis();
        int viewable = 0; List<Map<String, Object>> rows = new ArrayList<>();
        for (Object channel : channels) {
            if (!bool(api.call("IsChannelViewable", channel))) continue;
            int index = viewable++;
            if (index < offset || rows.size() >= limit) continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("number", text(api.call("GetChannelNumber", channel), 32));
            row.put("name", text(api.call("GetChannelName", channel), 128));
            row.put("stationId", number(api.call("GetStationID", channel)));
            List<Map<String, Object>> airings = new ArrayList<>();
            for (Object airing : array(api.call("GetAiringsOnChannelAtTime", channel, now, now + 1, false), 32)) {
                Map<String, Object> item = airing(airing); item.put("title", text(api.call("GetAiringTitle", airing), 256));
                airings.add(item);
            }
            row.put("currentAirings", airings); rows.add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>(); result.put("channelCount", channels.length);
        result.put("viewableChannelCount", viewable); result.put("offset", offset); result.put("channels", rows);
        result.put("epgUpdateState", text(api.call("GetEPGUpdateState"), 128)); return result;
    }

    /** Request one lineup update through documented stock channel APIs only. */
    synchronized Map<String, Object> refresh(Map<String, String> request) {
        String lineup = request.get("lineup");
        if (lineup == null || lineup.isEmpty() || lineup.length() > 128)
            throw new IllegalArgumentException("Exact advertised lineup required");
        boolean advertised = false;
        for (Object candidate : array(api.call("GetLocalMarketsFromEPGServer"), 1000))
            advertised |= lineup.equals(candidate);
        if (!advertised) throw new IllegalArgumentException("Lineup is not advertised by stock SageTV");
        Object channel = null;
        String number = null;
        for (Object candidate : array(api.call("GetChannelsOnLineup", lineup), 10000)) {
            for (Object value : array(api.call("GetChannelNumbersForLineup", candidate, lineup), 32)) {
                String candidateNumber = text(value, 32);
                if (!candidateNumber.isEmpty() && bool(api.call("IsChannelViewableOnNumberOnLineup", candidate, candidateNumber, lineup))) {
                    channel = candidate; number = candidateNumber; break;
                }
            }
            if (channel != null) break;
        }
        if (channel == null) throw new IllegalStateException("No viewable channel on exact lineup");
        long station = number(api.call("GetStationID", channel));
        String checkpoint = lineup + ":" + station + ":" + number + ":true";
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("lineup", lineup); result.put("stationId", station);
        result.put("channelNumber", number); result.put("viewable", true);
        result.put("checkpoint", checkpoint);
        result.put("epgUpdateState", text(api.call("GetEPGUpdateState"), 128));
        String operation = request.get("operation");
        if ("inspect".equals(operation)) return result;
        if (!"request".equals(operation)) throw new IllegalArgumentException("Guide refresh inspect/request required");
        confirm(request);
        if (!checkpoint.equals(request.get("expected_checkpoint")))
            throw new IllegalStateException("Lineup checkpoint changed; inspect before request");
        String id = request.get("request_id");
        if (id == null || !id.matches("[a-f0-9]{32}"))
            throw new IllegalArgumentException("Unique request ID required");
        Map<String, Object> prior = refreshes.get(id);
        if (prior != null) return prior; // never replay a timed-out request in this JVM
        if (refreshes.size() >= 16) throw new IllegalStateException("Guide refresh history full");
        idleExcept(null);
        // Reserve before changing SageTV state. The caller must inspect after an
        // uncertain response or a bridge restart, never blindly submit again.
        result.put("submitted", true); refreshes.put(id, result);
        try {
            api.call("SetChannelViewabilityForChannelNumberOnLineup", channel, number, lineup, false);
        } finally {
            api.call("SetChannelViewabilityForChannelNumberOnLineup", channel, number, lineup, true);
        }
        if (!bool(api.call("IsChannelViewableOnNumberOnLineup", channel, number, lineup)))
            throw new IllegalStateException("Channel visibility restoration failed");
        // Stock SageTV commits the lineup change and schedules its EPG update
        // when unused lineups are reconciled after the visibility toggle.
        api.call("RemoveUnusedLineups");
        result.put("restored", true);
        result.put("epgUpdateState", text(api.call("GetEPGUpdateState"), 128));
        return result; // accepted refresh request is not import-success proof
    }

    synchronized Map<String, Object> recording(Map<String, String> request) {
        String operation = request.get("operation");
        if ("start".equals(operation)) {
            confirm(request);
            String value = request.get("airing_id");
            if (value == null || !value.matches("[1-9][0-9]{0,8}")) throw new IllegalArgumentException("Exact current Airing ID required");
            int id = Integer.parseInt(value);
            for (Job job : jobs.values()) if (job.airingId == id) return status(job); // no Record replay
            if (jobs.size() >= 32) throw new IllegalStateException("Test recording history full");
            idleExcept(null);
            Object airing = api.call("GetAiringForID", id);
            if (airing == null || number(api.call("GetAiringID", airing)) != id)
                throw new IllegalArgumentException("Unknown exact Airing ID");
            Map<String, Object> state = airing(airing);
            if (!state.get("checkpoint").equals(request.get("expected_checkpoint")))
                throw new IllegalStateException("Airing changed; inspect guide first");
            long now = System.currentTimeMillis(), start = (Long)state.get("startMs"), end = (Long)state.get("endMs");
            if (start > now || end < now + 30000 || end - start > 6 * 3600000L)
                throw new IllegalArgumentException("Only current test airings with30s remaining and <=6h duration");
            if (!bool(api.call("IsChannelViewable", airing)) || bool(api.call("IsManualRecord", airing))
                    || api.call("GetMediaFileForAiring", airing) != null)
                throw new IllegalStateException("Do not replace a recording or unavailable channel");
            idleExcept(null);
            Job job = new Job(airing, id); jobs.put(job.id, job); job.submitted = true;
            // Stock Record is asynchronous. Acceptance is not actual recording proof.
            api.call("Record", airing);
            return status(job);
        }
        if (!"status".equals(operation) && !"stop".equals(operation))
            throw new IllegalArgumentException("Unknown recording operation");
        Job job = jobs.get(request.get("job_id"));
        if (job == null) throw new IllegalArgumentException("Unknown owned recording job; never infer ownership after restart");
        if ("stop".equals(operation) && !job.stopSubmitted) {
            confirm(request);
            Object media = api.call("GetMediaFileForAiring", job.airing);
            idleExcept(media);
            job.stopSubmitted = true; // uncertain cancellation cannot be auto-replayed
            api.call("CancelRecord", job.airing);
        }
        return status(job);
    }
    private Map<String, Object> status(Job job) {
        Object media = api.call("GetMediaFileForAiring", job.airing);
        Map<String, Object> result = new LinkedHashMap<>(); result.put("jobId", job.id); result.put("airingId", job.airingId);
        result.put("submitted", job.submitted); result.put("stopSubmitted", job.stopSubmitted);
        result.put("manualRecord", bool(api.call("IsManualRecord", job.airing)));
        result.put("mediaFileId", media == null ? 0 : number(api.call("GetMediaFileID", media)));
        result.put("recording", media != null && bool(api.call("IsFileCurrentlyRecording", media)));
        return result;
    }
    private Map<String, Object> airing(Object airing) {
        Map<String, Object> state = new LinkedHashMap<>();
        long id = number(api.call("GetAiringID", airing));
        long start = number(api.call("GetAiringStartTime", airing)), end = number(api.call("GetAiringEndTime", airing));
        state.put("airingId", id); state.put("startMs", start); state.put("endMs", end);
        // Exact public ID and immutable schedule bounds, not caller-chosen properties.
        state.put("checkpoint", id + ":" + start + ":" + end); return state;
    }
    private void idleExcept(Object ownedMedia) {
        if (array(api.call("GetUIContextNames"), 512).length != 0 || array(api.call("GetConnectedClients"), 512).length != 0)
            throw new IllegalStateException("Recording setup requires idle clients/UI");
        for (Object media : array(api.call("GetCurrentlyRecordingMediaFiles"), 512))
            if (ownedMedia == null || number(api.call("GetMediaFileID", media)) != number(api.call("GetMediaFileID", ownedMedia)))
                throw new IllegalStateException("Another recording is active");
    }
    private static void confirm(Map<String, String> request) {
        if (!"true".equals(request.get("confirm"))) throw new IllegalArgumentException("Recording change requires confirm=true");
    }
    private static boolean bool(Object value) {
        if (!(value instanceof Boolean)) throw new IllegalStateException("Public Boolean state unavailable");
        return (Boolean)value;
    }
    private static long number(Object value) {
        if (!(value instanceof Number)) throw new IllegalStateException("Public numeric state unavailable");
        return ((Number)value).longValue();
    }
    private static Object[] array(Object value, int max) {
        if (!(value instanceof Object[]) || ((Object[])value).length > max)
            throw new IllegalStateException("Bounded public inventory unavailable");
        return (Object[])value;
    }
    private static String text(Object value, int max) {
        String result = value == null ? "" : String.valueOf(value);
        return result.length() > max ? result.substring(0, max) : result;
    }
}
