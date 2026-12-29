package com.lukedev90.medassistant.tools;

import com.lukedev90.medassistant.dto.DoctorInfo;
import com.lukedev90.medassistant.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DoctorInfoTool {
    private final DoctorService doctorService;

    @Tool(description = "Buscar información de un médico por nombre o especialidad." +
            "Usar cuando el usuario pregunte por datos de un doctor, quien atiende una especialidad, " +
            "o información de contacto de un médico")
    public List<DoctorInfo> searchDoctors(
            @ToolParam(description = "Solo el apellido del médico o el nombre de" +
                    "la especialidad, sin títutlos como Dr. o Dra.")
            String query
    ){
        log.info("Tool invocada - searchDoctors: query: {} ", query);
      return doctorService.searchDoctors(query);
    }
}
