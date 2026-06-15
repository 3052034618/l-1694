package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.entity.ElectronicContract;
import com.travel.platform.service.ContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;

    @PostMapping
    public Result<ElectronicContract> createContract(@RequestParam Long orderId) {
        ElectronicContract contract = contractService.createContract(orderId);
        return Result.success("合同创建成功", contract);
    }

    @GetMapping
    public Result<List<ElectronicContract>> getMyContracts(
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<ElectronicContract> contracts = contractService.getMyContracts(pageNum, pageSize);
        return Result.success(contracts);
    }

    @GetMapping("/{id}")
    public Result<ElectronicContract> getContractDetail(@PathVariable Long id) {
        ElectronicContract contract = contractService.getContractDetail(id);
        return Result.success(contract);
    }

    @PostMapping("/{id}/sign")
    public Result<ElectronicContract> signContract(
            @PathVariable Long id,
            @RequestParam String signature) {
        ElectronicContract contract = contractService.signContract(id, signature);
        return Result.success("签署成功", contract);
    }
}
