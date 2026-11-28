package com.hcl.domino.admin;

import com.hcl.domino.misc.INumberEnum;
import com.hcl.domino.misc.NotesConstants;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.Map;

public interface ServerStatistics {
  enum Flag implements INumberEnum<Short> {
    UNIQUE(NotesConstants.ST_UNIQUE),
    ADDITIVE(NotesConstants.ST_ADDITIVE),
    RESETABLE(NotesConstants.ST_RESETABLE);
    private final short value;
    private Flag(short value) {
      this.value = value;
    }
    
    @Override
    public long getLongValue() {
      return value;
    }
    @Override
    public Short getValue() {
      return value;
    }
  }
  
  /**
   * Updates or creates a statistic with an {@code int} value.
   * 
   * @param facility the name of the facility housing the statistic
   * @param statName the name of the statistic
   * @param flags {@link Flag}s to apply to the statistic
   * @param value the new value for the statistic
   */
  void updateStatistic(String facility, String statName, Collection<Flag> flags, int value);
  
  /**
   * Updates or creates a statistic with a {@code String} value.
   * 
   * @param facility the name of the facility housing the statistic
   * @param statName the name of the statistic
   * @param flags {@link Flag}s to apply to the statistic
   * @param value the new value for the statistic
   */
  void updateStatistic(String facility, String statName, Collection<Flag> flags, String value);
  
  /**
   * Updates or creates a statistic with a {@code double} value.
   * 
   * @param facility the name of the facility housing the statistic
   * @param statName the name of the statistic
   * @param flags {@link Flag}s to apply to the statistic
   * @param value the new value for the statistic
   */
  void updateStatistic(String facility, String statName, Collection<Flag> flags, double value);
  
  /**
   * Updates or creates a statistic with a {@code TemporalAccessor} value.
   * 
   * @param facility the name of the facility housing the statistic
   * @param statName the name of the statistic
   * @param flags {@link Flag}s to apply to the statistic
   * @param value the new value for the statistic
   */
  void updateStatistic(String facility, String statName, Collection<Flag> flags, TemporalAccessor value);
  
  /**
   * Resets an existing statistic that was created with {@link Flag#RESETABLE}.
   * 
   * @param facility the name of the facility housing the statistic
   * @param statName the name of the statistic
   */
  void resetStatistic(String facility, String statName);
  
  /**
   * Resets an existing statistic.
   * 
   * @param facility the name of the facility housing the statistic
   * @param statName the name of the statistic
   */
  void deleteStatistic(String facility, String statName);

  /**
   * Retrieves the statistics for a given server, facility and stat names.
   *
   * @param server the name of the server
   * @param facility the name of the facility
   * @param statName the name of the statistic
   * @return a {@code Map} containing the statistic names and their corresponding values
   * @since 1.57.0
   */
  Map<String, String> fetchFromServer(String server, String facility, String statName);
}
