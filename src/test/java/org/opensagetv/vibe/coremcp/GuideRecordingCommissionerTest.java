package org.opensagetv.vibe.coremcp;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Typed public-API current guide and bridge-owned recording custody. */
public final class GuideRecordingCommissionerTest {
    static class Api implements SetupCommissioner.Api {
        final Object channel=new Object(), airing=new Object(), media=new Object(), other=new Object();
        long start=System.currentTimeMillis()-60000, end=System.currentTimeMillis()+180000;
        boolean recorded, busy, unknown, otherRecording, manual, visible=true; int recordCalls, stopCalls, visibilityWrites;
        public Object call(String name,Object... args) {
            switch(name) {
                case "GetAllChannels": return new Object[]{channel};
                case "IsChannelViewable": return visible;
                case "GetChannelNumber": return "5.1";
                case "GetChannelName": return "WMAQ";
                case "GetStationID": return 201;
                case "GetAiringsOnChannelAtTime": return new Object[]{airing};
                case "GetEPGUpdateState": return "Idle";
                case "GetLocalMarketsFromEPGServer": return new String[]{"FTA_60177"};
                case "GetChannelsOnLineup": return "FTA_60177".equals(args[0])?new Object[]{channel}:new Object[0];
                case "GetChannelNumbersForLineup": return new String[]{"5.1"};
                case "IsChannelViewableOnNumberOnLineup": return visible;
                case "SetChannelViewabilityForChannelNumberOnLineup": visibilityWrites++;visible=(Boolean)args[3];return null;
                case "RemoveUnusedLineups": if (!visible || visibilityWrites != 2) throw new AssertionError("Reconcile only after restoration"); return null;
                case "GetAiringID": return 101;
                case "GetAiringTitle": return "Test current programme";
                case "GetAiringStartTime": return start;
                case "GetAiringEndTime": return end;
                case "GetAiringForID": return ((Integer)args[0])==101?airing:null;
                case "GetUIContextNames": case "GetConnectedClients": return busy?new Object[]{"user"}:new Object[0];
                case "GetCurrentlyRecordingMediaFiles": return unknown?null:otherRecording?new Object[]{other}:recorded?new Object[]{media}:new Object[0];
                case "GetMediaFileForAiring": return recorded?media:null;
                case "GetMediaFileID": return args[0]==media?42:43;
                case "IsFileCurrentlyRecording": return recorded;
                case "IsManualRecord": return manual;
                case "Record": recordCalls++; recorded=true;manual=true;return new Object(); // async token, not Boolean true
                case "CancelRecord": stopCalls++;recorded=false;manual=false;return null;
                default:throw new AssertionError("Unexpected public API "+name);
            }
        }
    }
    static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    static void reject(Runnable action){try{action.run();throw new AssertionError("Expected rejection");}catch(IllegalArgumentException|IllegalStateException expected){}}
    static Map<String,String> request(String op){Map<String,String> r=new LinkedHashMap<>();r.put("operation",op);return r;}
    @SuppressWarnings("unchecked") public static void main(String[] args){
        Api api=new Api();GuideRecordingCommissioner control=new GuideRecordingCommissioner(api);
        Map<String,Object> guide=control.guide(0,25);
        check(guide.get("viewableChannelCount").equals(1),"bounded viewable guide");
        Map<String,Object> row=((List<Map<String,Object>>)guide.get("channels")).get(0);
        String checkpoint=(String)((List<Map<String,Object>>)row.get("currentAirings")).get(0).get("checkpoint");
        reject(()->control.guide(-1,25));reject(()->control.guide(0,51));
        check(((List<?>)control.guide(1,1).get("channels")).isEmpty(),"pagination");
        Map<String,String> refresh=request("inspect");refresh.put("lineup","FTA_60177");
        Map<String,Object> inspected=control.refresh(refresh);
        check(inspected.get("viewable").equals(true),"exact viewability inspection");
        refresh.put("operation","request");refresh.put("request_id","aabbccddeeff00112233445566778899");
        refresh.put("expected_checkpoint",(String)inspected.get("checkpoint"));
        reject(()->control.refresh(refresh));
        refresh.put("confirm","true");api.busy=true;reject(()->control.refresh(refresh));api.busy=false;
        api.unknown=true;reject(()->control.refresh(refresh));api.unknown=false;
        refresh.put("expected_checkpoint","stale");reject(()->control.refresh(refresh));
        refresh.put("expected_checkpoint",(String)inspected.get("checkpoint"));
        check(api.visibilityWrites==0,"failed guide requests never toggle visibility");
        Map<String,Object> refreshed=control.refresh(refresh);
        check(Boolean.TRUE.equals(refreshed.get("restored"))&&api.visible&&api.visibilityWrites==2,
                "one toggle and immediate exact restoration");
        check(control.refresh(refresh)==refreshed&&api.visibilityWrites==2,"duplicate refresh request never replays");
        refresh.put("lineup","unadvertised");reject(()->control.refresh(refresh));
        Map<String,String> start=request("start");start.put("confirm","true");start.put("airing_id","101");start.put("expected_checkpoint",checkpoint);
        start.put("confirm","false");reject(()->control.recording(start));start.put("confirm","true");
        api.busy=true;reject(()->control.recording(start));api.busy=false;
        api.unknown=true;reject(()->control.recording(start));api.unknown=false;
        api.otherRecording=true;reject(()->control.recording(start));api.otherRecording=false;
        start.put("expected_checkpoint","stale");reject(()->control.recording(start));start.put("expected_checkpoint",checkpoint);
        api.visible=false;reject(()->control.recording(start));api.visible=true;
        api.manual=true;reject(()->control.recording(start));api.manual=false;
        check(api.recordCalls==0,"invalid/busy/stale/unknown never records");
        Map<String,Object> first=control.recording(start), duplicate=control.recording(start);
        check(api.recordCalls==1&&first.get("jobId").equals(duplicate.get("jobId")),"no recording replay after uncertain response");
        check(first.get("recording").equals(true)&&first.get("mediaFileId").equals(42L),"actual media readback distinct from async Record token");
        Map<String,String> status=request("status");status.put("job_id",(String)first.get("jobId"));
        check(control.recording(status).get("recording").equals(true),"read-only owned status");
        reject(()->new GuideRecordingCommissioner(api).recording(status));
        Map<String,String> stop=request("stop");stop.put("job_id",(String)first.get("jobId"));stop.put("confirm","true");
        api.otherRecording=true;reject(()->control.recording(stop));api.otherRecording=false;
        api.busy=true;reject(()->control.recording(stop));api.busy=false;
        check(control.recording(stop).get("recording").equals(false),"owned cancellation observed");
        control.recording(stop);check(api.stopCalls==1,"no CancelRecord replay");
        reject(()->control.recording(request("delete")));
        System.out.println("PASS bounded guide/owned current recording, async acknowledgement, no replay/unrelated cancellation, idle and status");
    }
}
