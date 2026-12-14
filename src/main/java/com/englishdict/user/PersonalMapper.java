package com.englishdict.user;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PersonalMapper {
    Long userId(@Param("loginName") String loginName);
    int activeEntryExists(@Param("entryId") long entryId);
    int favoriteExists(@Param("userId") long userId, @Param("entryId") long entryId);
    void addFavorite(@Param("userId") long userId, @Param("entryId") long entryId);
    void deleteFavorite(@Param("userId") long userId, @Param("entryId") long entryId);
    List<WordRow> favorites(@Param("userId") long userId);
    List<WordRow> history(@Param("userId") long userId, @Param("limit") int limit);
    void recordLookup(@Param("userId") long userId, @Param("entryId") long entryId);

    record WordRow(long entryId, String headword, String glossZh, LocalDateTime at) {}
}
