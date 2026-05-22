package dataproviders;

import org.testng.annotations.DataProvider;
import utils.ExcelUtils;

public class TestDataProvider {

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return ExcelUtils.readSheet("src/test/resources/testdata.xlsx", "Login");
    }
}
