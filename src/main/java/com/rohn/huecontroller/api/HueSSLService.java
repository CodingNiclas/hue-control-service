package com.rohn.huecontroller.api;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.BasicHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.TrustSelfSignedStrategy;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.Collection;

;

public class HueSSLService {


    /**
     * Load CA cert(s) from a PEM file located in resources (e.g. src/main/resources/bridge_ca_bundle.pem)
     * and create a RestTemplate trusting those CA certs.
     */
    @Bean
    public RestTemplate hueRestTemplate() throws Exception {
        // 1) Load PEM CA certificates from classpath
        try (InputStream pemStream = getClass().getResourceAsStream("/bridge/huebridge_cacert_bundle.pem")) {
            if (pemStream == null) throw new IllegalStateException("huebridge_cacert_bundle.pem not found in resources");

            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            Collection<? extends Certificate> certs = cf.generateCertificates(pemStream);
            if (certs.isEmpty()) throw new IllegalStateException("No certificates found in PEM");

            // 2) Create an in-memory KeyStore and put the CA certs into it
            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType()); // usually "JKS"
            trustStore.load(null); // initialize empty
            int n = 0;
            for (Certificate cert : certs) {
                String alias = "hue-ca-" + (n++);
                trustStore.setCertificateEntry(alias, cert);
            }

            // 3) Build SSLContext that trusts that KeyStore
            SSLContext sslContext = SSLContexts.custom()
                    .loadTrustMaterial(trustStore, null) // null => use the KeyStore as trust material
                    .build();

            HttpClientBuilder clientBuilder = HttpClients.custom();

           /* ConnectionSocketFactory sslsf =
                    new SSLConnectionSocketFactory(sslContext, new DefaultHostnameVerifier());*/

            SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(
                    SSLContexts.custom().loadTrustMaterial(null, new TrustSelfSignedStrategy()).build(),
                    NoopHostnameVerifier.INSTANCE);

            Registry<ConnectionSocketFactory> socketFactoryRegistry =
                    RegistryBuilder.<ConnectionSocketFactory>create()
                            .register("https", sslsf)
                            .register("http", new PlainConnectionSocketFactory())
                            .build();

            BasicHttpClientConnectionManager connectionManager =
                    new BasicHttpClientConnectionManager(socketFactoryRegistry);

            clientBuilder.setConnectionManager(connectionManager);

            CloseableHttpClient httpClient = clientBuilder.build();

            HttpComponentsClientHttpRequestFactory requestFactory =
                    new HttpComponentsClientHttpRequestFactory(httpClient);

            return new RestTemplate(requestFactory);


        }
    }
}




