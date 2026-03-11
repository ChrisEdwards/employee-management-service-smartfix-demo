package com.example.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class EmployeeServiceSecurityTest {

  private EmployeeService employeeService;

  @BeforeEach
  public void setup() {
    employeeService = new EmployeeService();
  }

  @Test
  public void testFetchDataFromUrl_RejectsInternalIpAddress() {
    String result = employeeService.fetchDataFromUrl("http://127.0.0.1:8080/admin");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsLocalhostUrl() {
    String result = employeeService.fetchDataFromUrl("http://localhost/internal");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsPrivateNetworkUrl() {
    String result = employeeService.fetchDataFromUrl("http://192.168.1.1/admin");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsMetadataServiceUrl() {
    String result = employeeService.fetchDataFromUrl("http://169.254.169.254/latest/meta-data/");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsUnauthorizedDomain() {
    String result = employeeService.fetchDataFromUrl("http://evil.com/malicious");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsFileProtocol() {
    String result = employeeService.fetchDataFromUrl("file:///etc/passwd");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsNullUrl() {
    String result = employeeService.fetchDataFromUrl(null);

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsEmptyUrl() {
    String result = employeeService.fetchDataFromUrl("");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsMalformedUrl() {
    String result = employeeService.fetchDataFromUrl("not-a-valid-url");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_RejectsUrlWithoutScheme() {
    String result = employeeService.fetchDataFromUrl("example.com/path");

    assertThat(result).isEqualTo("Error fetching URL: URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_AllowsWhitelistedDomain() {
    String result = employeeService.fetchDataFromUrl("http://api.example.com/data");

    assertThat(result).startsWith("Error fetching URL:");
    assertThat(result).doesNotContain("URL not allowed");
  }

  @Test
  public void testFetchDataFromUrl_AllowsWhitelistedDomainWithHttps() {
    String result = employeeService.fetchDataFromUrl("https://data.example.com/endpoint");

    assertThat(result).startsWith("Error fetching URL:");
    assertThat(result).doesNotContain("URL not allowed");
  }
}
