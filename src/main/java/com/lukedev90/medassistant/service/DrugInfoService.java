package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.dto.DrugInfo;

public interface DrugInfoService {
    DrugInfo getDrugInfo(String drugName);
}
