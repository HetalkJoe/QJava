package com.example.qmovie.data.remote.mapper;

import com.example.qmovie.data.model.CastMember;
import com.example.qmovie.data.remote.response.CastDto;
import java.util.ArrayList;
import java.util.List;

public class CastMapper {

    public static CastMember toDomain(CastDto dto) {
        return new CastMember(
            dto.getId(),
            dto.getName(),
            dto.getCharacter(),
            dto.getProfilePath()
        );
    }

    public static List<CastMember> toDomainList(List<CastDto> dtos) {
        if (dtos == null) return new ArrayList<>();
        List<CastMember> members = new ArrayList<>(dtos.size());
        for (CastDto dto : dtos) {
            members.add(toDomain(dto));
        }
        return members;
    }
}
