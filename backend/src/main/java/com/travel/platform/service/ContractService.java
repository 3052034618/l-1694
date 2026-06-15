package com.travel.platform.service;

import com.travel.platform.entity.ElectronicContract;

import java.util.List;

public interface ContractService {

    ElectronicContract createContract(Long orderId);

    ElectronicContract getContractDetail(Long contractId);

    ElectronicContract signContract(Long contractId, String signature);

    List<ElectronicContract> getMyContracts(Integer pageNum, Integer pageSize);
}
