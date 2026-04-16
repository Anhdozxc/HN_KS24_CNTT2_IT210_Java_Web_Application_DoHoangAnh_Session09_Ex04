package com.exercise.exercise04.service;

import com.exercise.exercise04.model.MerchantRegistrationForm;
import com.exercise.exercise04.repository.MerchantRepository;
import org.springframework.stereotype.Service;

@Service
public class MerchantService {

    private final MerchantRepository merchantRepository;

    public MerchantService(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    public long completeRegistration(MerchantRegistrationForm form) {
        return merchantRepository.save(form);
    }
}

