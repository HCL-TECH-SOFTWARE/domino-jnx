package com.hcl.domino.jna.admin;

import static com.hcl.domino.commons.data.types.JNXTypeUtil.word;

import com.hcl.domino.admin.ServerStatistics;
import com.hcl.domino.commons.data.types.TypedConstants;
import com.hcl.domino.data.types.WORD;
import com.hcl.domino.jna.data.JNADominoDateTime;
import com.hcl.domino.jna.internal.DisposableMemory;
import com.hcl.domino.jna.internal.Mem;
import com.hcl.domino.jna.internal.NotesStringUtils;
import com.hcl.domino.jna.internal.capi.NotesCAPI;
import com.hcl.domino.jna.internal.gc.handles.DHANDLE;
import com.hcl.domino.jna.internal.gc.handles.LockUtil;
import com.hcl.domino.misc.DominoEnumUtil;
import com.hcl.domino.util.JNXStringUtil;
import com.sun.jna.Memory;
import com.sun.jna.ptr.IntByReference;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * JNA implementation of {@link ServerStatistics}
 * 
 * @since 1.37.0
 */
public class JNAServerStatistics implements ServerStatistics {

  @Override
  public void updateStatistic(String facility, String statName, Collection<Flag> flags, int value) {
    Memory facilityMem = NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = NotesStringUtils.toLMBCS(statName, true);
    WORD flagsVal = word(DominoEnumUtil.toBitField(Flag.class, flags));
    try(DisposableMemory valueMem = new DisposableMemory(4)) {
      valueMem.setInt(0, value);
      NotesCAPI.get().StatUpdate(facilityMem, statNameMem, flagsVal, TypedConstants.VT_LONG, valueMem).orElseThrow();
    }
  }

  @Override
  public void updateStatistic(String facility, String statName, Collection<Flag> flags,
      String value) {
    Memory facilityMem = NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = NotesStringUtils.toLMBCS(statName, true);
    WORD flagsVal = word(DominoEnumUtil.toBitField(Flag.class, flags));
    Memory valueMem = NotesStringUtils.toLMBCS(value, true);
    NotesCAPI.get().StatUpdate(facilityMem, statNameMem, flagsVal, TypedConstants.VT_TEXT, valueMem).orElseThrow();
  }

  @Override
  public void updateStatistic(String facility, String statName, Collection<Flag> flags,
      double value) {
    Memory facilityMem = NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = NotesStringUtils.toLMBCS(statName, true);
    WORD flagsVal = word(DominoEnumUtil.toBitField(Flag.class, flags));
    try(DisposableMemory valueMem = new DisposableMemory(8)) {
      valueMem.setDouble(0, value);
      NotesCAPI.get().StatUpdate(facilityMem, statNameMem, flagsVal, TypedConstants.VT_NUMBER, valueMem).orElseThrow();
    }
  }

  @Override
  public void updateStatistic(String facility, String statName, Collection<Flag> flags,
      TemporalAccessor value) {
    Memory facilityMem = NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = NotesStringUtils.toLMBCS(statName, true);
    WORD flagsVal = word(DominoEnumUtil.toBitField(Flag.class, flags));
    try(DisposableMemory valueMem = new DisposableMemory(8)) {
      JNADominoDateTime dt = JNADominoDateTime.from(value);
      int[] innards = dt.getInnards();
      valueMem.setInt(0, innards[0]);
      valueMem.setInt(4, innards[1]);
      NotesCAPI.get().StatUpdate(facilityMem, statNameMem, flagsVal, TypedConstants.VT_TIMEDATE, valueMem).orElseThrow();
    }
  }

  @Override
  public void resetStatistic(String facility, String statName) {
    Memory facilityMem = NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = NotesStringUtils.toLMBCS(statName, true);
    NotesCAPI.get().StatReset(facilityMem, statNameMem).orElseThrow();
  }

  @Override
  public void deleteStatistic(String facility, String statName) {
    Memory facilityMem = NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = NotesStringUtils.toLMBCS(statName, true);
    NotesCAPI.get().StatDelete(facilityMem, statNameMem);
  }

  @Override
  public Map<String, String> fetchFromServer(String server, String facility, String statName) {
    Objects.requireNonNull(server, "server cannot be null");

    Memory serverMem = NotesStringUtils.toLMBCS(server, true);
    Memory facilityMem = JNXStringUtil.isEmpty(facility) ? null : NotesStringUtils.toLMBCS(facility, true);
    Memory statNameMem = JNXStringUtil.isEmpty(statName) ? null : NotesStringUtils.toLMBCS(statName, true);
    DHANDLE.ByReference rethTable = DHANDLE.newInstanceByReference();
    IntByReference retSize = new IntByReference();

    NotesCAPI.get().NSFGetServerStats(serverMem, facilityMem, statNameMem, rethTable, retSize).orElseThrow();

    return LockUtil.lockHandle(rethTable, hTableByVal -> {
      if (hTableByVal.isNull()) {
        return Collections.emptyMap();
      }
      try {
        int size = retSize.getValue();
        String text = Mem.OSLockObject(hTableByVal, ptr -> size <= 0 ? "" : NotesStringUtils.fromLMBCS(ptr, size));
        return parseStatistics(text);
      } finally {
        Mem.OSMemFree(hTableByVal);
      }
    });

  }

  /**
   * Parses "name\tvalue\n" records into "name=value" strings; package-private so it can be unit-tested without Domino.
   *
   * @param text the text to parse
   * @return a map of statistic names and values
   */
  static Map<String, String> parseStatistics(String text) {
    Map<String, String> result = new LinkedHashMap<>(); // keep the insertion order

    for (String record : text.split("\n")) {

      // Not sure if there is \r in the records, but just in case, remove it. Also remove null characters.
      String line = record.replace("\r", "").replace("\0", "");

      int tab = line.indexOf('\t');
      if (tab <= 0) {
        continue; // paranoid skip for blank or malformed records
      }

      result.put(line.substring(0, tab).trim(), line.substring(tab + 1).trim());
    }
    return result;
  }

}
