package com.albert.catalog.product.service

import com.albert.catalog.IntegrationTest
import com.albert.catalog.product.repository.ProductRepository
import io.kotest.matchers.shouldBe
import org.springframework.mock.web.MockMultipartFile

class ProductImportServiceIT(
    private val productImportService: ProductImportService,
    private val productRepository: ProductRepository,
) : IntegrationTest({

    "should correctly import products from CSV file" {
        // Given
        productRepository.count() shouldBe 0
        
        val csvContent = TEST_CSV_DATA
        val csvFile = MockMultipartFile(
            "file",
            "test_products.csv",
            "text/csv",
            csvContent.toByteArray()
        )

        // When
        val result = productImportService.importProductsFromCsv(csvFile)

        // Then
        result.importedCount shouldBe 20
        productRepository.count() shouldBe 20

        // Verify some specific products were imported correctly
        val allProducts = productRepository.findAll()
        
        val product1 = allProducts.find { it.goldId == "72933054" }
        product1?.let {
            it.longName shouldBe "NŮŽKY VELKÉ KOV."
            it.shortName shouldBe "NŮŽKY VELKÉ KOV."
            it.unitType.name shouldBe "PIECE"
            it.healthyCategory.csvValue shouldBe "Other"
        }

        val product2 = allProducts.find { it.goldId == "39119463" }
        product2?.let {
            it.longName shouldBe "JOGURT SMET.KUNÍN JAHŮDKA 150G"
            it.shortName shouldBe "JOG.KUNÍN JAH.150G"
            it.unitType.name shouldBe "PIECE"
            it.healthyCategory.csvValue shouldBe "Processed Meat & Dairy"
        }

        val product3 = allProducts.find { it.goldId == "03722510" }
        product3?.let {
            it.longName shouldBe "BONBONY LENTILKY 28G"
            it.shortName shouldBe "BONB.LENTILKY 28G"
            it.unitType.name shouldBe "PIECE"
            it.healthyCategory.csvValue shouldBe "Other"
        }
    }
})

private const val TEST_CSV_DATA = """uuid,gold_id,long_name,short_name,iow_unit_type,healthy_category
d3cd0675-a1f7-4aa6-835c-8191eae20343,72933054,NŮŽKY VELKÉ KOV.,NŮŽKY VELKÉ KOV.,PIECE,Other
e470ba23-af86-48a3-9519-f3cc0493e860,73842336,UNI B&J PEANUT BUTTER 500ML,UNI B&J PEAN.BUTT500,PIECE,Other
c0bf2d9d-5da0-4913-9e96-2d60c66f8be0,23494593,KASTROL 20X10CM LT1170,KASTROL,PIECE,Other
c28f6421-881b-46ea-a0b4-4bc99a1c92b7,99058671,RÝSOV.SOUPR.5 DÍLŮ,RÝSOV.SOUPR.5 DÍLŮ,PIECE,Other
c71ee069-779a-4827-8f24-685e585974ea,39119463,JOGURT SMET.KUNÍN JAHŮDKA 150G,JOG.KUNÍN JAH.150G,PIECE,Processed Meat & Dairy
91fbbe76-e6b3-4706-8c5e-10c932ec3caf,32346387,SG NIVEA DEEP M 250ML,SG NIVEA DEEP 250ML,PIECE,Other
ce966cc0-3841-45c7-abd7-c2403d6f43ea,82205831,PL.VODA ASTRID SOFT SKIN 200ML,PL.VODA ASTRID 200ML,PIECE,Other
4e632ed0-5100-4c7c-8a91-66c79562165c,70016063,ORAL B EL ZK VITALITY CROSS AC,ZK OB EL. VITALITY,PIECE,Other
6b721b74-483b-4f2a-b8a7-40c7198def02,45013967,ZK SENS.GENTLE CARE 3KS,ZK SENS.GENTLE CARE,PIECE,Other
7cc28990-355d-4212-829c-6d4acfb359f8,66833567,HELLO POMERANČ 100% 1L,HELLO POMER. 100% 1L,PIECE,Other
0d653d8c-3b51-45ec-9700-27219e337fc6,95634547,POLŠTÁŘ VÁNOČNÍ S LED SVĚTLEM,POLŠTÁŘ S LED SVĚT.,PIECE,Other
68c2e21e-ef19-4c5a-8470-7a07c9eecad7,10970162,SVÍČKA KUŽEL 22X240 LAK BÍLÁ,SV. KUŽEL 22X240 L B,PIECE,Other
0ea0891b-3bae-4a6d-95bd-1fc90b571678,86243621,SADA NEREZ.NÁDOBÍ CUISINO 7D,SADA NEREZ.NÁDOBÍ CU,PIECE,Other
fc9e807f-2e65-4d73-8f0e-8480ca9be4f4,95626097,WC BLOK BREF DELUXE MAGN.3*50G,BREF DELUXE MAGN,PIECE,Other
0dc5c1fb-d352-4286-8fde-c9aaaeb8566b,94811605,OPAVIA TATRANKY ČOKOLÁD. 47G,OP TATRANKY ČOKO 47G,PIECE,Other
fcf6102d-1c2d-4189-80a0-efb2d1a7705e,57202591,PŘÁNÍ DO OBÁLKY L,PŘÁNÍ DO OBÁLKY L,PIECE,Other
2607d5cf-dbb3-4499-9640-a330b297601a,89110204,ALB ČAJOVÉ SVÍČKY 100KS,ALB ČAJ. SV. 100KS,PIECE,Other
c9c3e76b-37d5-42cc-8191-b77f0dc53acd,96670655,TEMPEROVÉ BARVY 1/10,TEMPEROVÉ BARVY 1/10,PIECE,Other
69cc0db3-72e1-438a-b1bb-182c1e9d9407,03722510,BONBONY LENTILKY 28G,BONB.LENTILKY 28G,PIECE,Other
eb0d75fe-0f27-4c46-83f7-8f33aa206928,26443993,SEDLČ.HERMELÍN SMETANOVÝ 100 G,SEDL.HERME.SMET.100G,PIECE,Processed Meat & Dairy"""
