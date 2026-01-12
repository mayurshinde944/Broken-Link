Feature: Broken link check on website
@BDD
  Scenario: Verify broken links on website and generate report
    Given user opens the website
    When user crawls the website and validates all links
    Then broken link report should be generated
