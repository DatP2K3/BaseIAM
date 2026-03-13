package com.online.pdai.service;

import java.util.List;

import com.online.pdai.dto.request.UserStatisticRequest;
import com.online.pdai.dto.response.UserStatisticDTO;

public interface UserStatisticService {
    List<UserStatisticDTO> aggregate(UserStatisticRequest request);
}
