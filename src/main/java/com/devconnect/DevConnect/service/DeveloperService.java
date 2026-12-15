package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;

public interface DeveloperService {
    List<DeveloperResponseDTO> list();
    DeveloperResponseDTO get(Long id);
    List<DeveloperResponseDTO> search(String skill);
    DeveloperResponseDTO create(CreateDeveloperRequestDTO request);
    DeveloperResponseDTO replace(Long id, UpdateDeveloperRequestDTO request);
    DeveloperResponseDTO patch(Long id, PatchDeveloperRequestDTO request);
}
