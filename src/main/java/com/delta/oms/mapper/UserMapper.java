package com.delta.oms.mapper;

import com.delta.oms.entity.User;
import com.delta.oms.dto.response.UserResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
