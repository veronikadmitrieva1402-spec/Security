package ru.mirea.security.dto;

import ru.mirea.security.domain.RequestStatus;

public class UpdateRequestDto {
    public String objectAddress;
    public String serviceTypeId;
    public RequestStatus status;
    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(10) public int riskLevel = 1;
    public boolean urgent;
    @jakarta.validation.constraints.NotNull public Long version;
}
