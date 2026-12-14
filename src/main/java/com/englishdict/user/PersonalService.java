package com.englishdict.user;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonalService {
    private final PersonalMapper mapper;

    public PersonalService(PersonalMapper mapper) {
        this.mapper = mapper;
    }

    private long userId(String loginName) {
        Long id = mapper.userId(loginName);
        if (id == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "当前用户不可用");
        return id;
    }

    private void requireEntry(long entryId) {
        if (mapper.activeEntryExists(entryId) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "未找到该词条");
        }
    }

    public List<PersonalMapper.WordRow> favorites(String loginName) {
        return mapper.favorites(userId(loginName));
    }

    public List<PersonalMapper.WordRow> history(String loginName, int limit) {
        return mapper.history(userId(loginName), Math.min(Math.max(limit, 1), 20));
    }

    public boolean isFavorite(String loginName, long entryId) {
        return mapper.favoriteExists(userId(loginName), entryId) > 0;
    }

    @Transactional
    public void save(String loginName, long entryId) {
        long userId = userId(loginName);
        requireEntry(entryId);
        mapper.addFavorite(userId, entryId);
    }

    @Transactional
    public void remove(String loginName, long entryId) {
        mapper.deleteFavorite(userId(loginName), entryId);
    }

    @Transactional
    public void record(String loginName, long entryId) {
        long userId = userId(loginName);
        requireEntry(entryId);
        mapper.recordLookup(userId, entryId);
    }
}
