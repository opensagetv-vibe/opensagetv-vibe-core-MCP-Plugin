package org.opensagetv.vibe.coremcp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bounded public STV audio inventory, never an audio selector/player hook. */
final class AudioLanguageState {
    static Map<String,Object> describe(Object inventory,Object selected) {
        Map<String,Object> out=new LinkedHashMap<String,Object>();
        out.put("observed",Boolean.FALSE);
        if(!(inventory instanceof String[])||((String[])inventory).length>128
                ||selected!=null&&!(selected instanceof String))return out;
        List<String> languages=new ArrayList<String>();
        for(String value:(String[])inventory){
            if(value==null||value.length()>256)return out;
            languages.add(value);
        }
        String language=selected==null?"":(String)selected;
        if(language.length()>256)return out;
        int index=-1,matches=0;
        for(int i=0;i<languages.size();i++)if(languages.get(i).equals(language)){index=i;matches++;}
        out.put("observed",Boolean.TRUE);out.put("languages",languages);
        out.put("selectedLanguage",language);
        // Equal/unknown labels do not prove an ordinal; never guess first.
        out.put("selectedIndex",Integer.valueOf(matches==1?index:-1));
        return out;
    }
}
