@login
Feature: User Login
  As a customer
  I want to log in to the application
  So that I can browse and purchase products

  Background:
    Given I am on the login page

  @smoke @regression
  Scenario: Valid user logs in successfully
    When I login with username "standard_user" and password "secret_sauce"
    Then I should be redirected to the inventory page

  @regression
  Scenario: Locked out user sees an error
    When I login with username "locked_out_user" and password "secret_sauce"
    Then I should see an error message containing "locked out"

  @regression
  Scenario Outline: Login validation with multiple users
    When I login with username "<username>" and password "<password>"
    Then the login result should be "<result>"

    Examples:
      | username        | password     | result   |
      | standard_user   | secret_sauce | success  |
      | locked_out_user | secret_sauce | failure  |
      | problem_user    | secret_sauce | success  |
      | invalid_user    | wrong_pass   | failure  |
