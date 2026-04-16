package com.exercise.exercise04.repository;

import com.exercise.exercise04.model.MerchantRegistrationForm;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class MerchantRepositoryTest {

    @Test
    void saveShouldInsertOneRecordAndReturnId() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        dataSource.setUsername("sa");
        dataSource.setPassword("");

        MerchantRepository repository = new MerchantRepository(new JdbcTemplate(dataSource));

        MerchantRegistrationForm form = new MerchantRegistrationForm();
        form.setFullName("Dang Thanh Binh");
        form.setEmail("Binh@gmail.com");
        form.setPhone("0900000000");
        form.setCitizenId("012345678901");
        form.setShopName("Shop A");
        form.setBusinessType("Thoi trang");
        form.setShopAddress("Ha Noi");
        form.setTaxCode("0101234567");
        form.setDescription("Test");

        long id = repository.save(form);

        Assertions.assertTrue(id > 0);
        Assertions.assertEquals(1, repository.countAll());
    }
}

