package cucumber.context;

import pages.DynamicWaitsPage;
import pages.HomePage;
import pages.PracticePage;

public class PageObjectManager {

    private HomePage homePage;
    private PracticePage practicePage;
    private DynamicWaitsPage dynamicWaitsPage;

    public HomePage getHomePage() {
        if (homePage == null) {
            homePage = new HomePage();
        }
        return homePage;
    }

    public void setHomePage(HomePage homePage) {
        this.homePage = homePage;
    }

    public void setPracticePage(PracticePage practicePage) {
        this.practicePage = practicePage;
    }

    public void setDynamicWaitsPage(DynamicWaitsPage dynamicWaitsPage) {
        this.dynamicWaitsPage = dynamicWaitsPage;
    }

    public PracticePage getLoginPage() {
        if (practicePage == null) {
            practicePage = new PracticePage();
        }
        return practicePage;
    }

    public DynamicWaitsPage getDynamicWaitsPage() {
        if (dynamicWaitsPage == null) {
            dynamicWaitsPage = new DynamicWaitsPage();
        }
        return dynamicWaitsPage;
    }
}