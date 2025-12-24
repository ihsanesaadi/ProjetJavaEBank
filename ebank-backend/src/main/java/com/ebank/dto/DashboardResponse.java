package com.ebank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private String rib;
    private BigDecimal solde;
    private List<OperationDTO> dernieresOperations;
    private List<CompteInfo> autresComptes;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompteInfo {
        private Long id;
        private String rib;
        private BigDecimal solde;
    }
}
