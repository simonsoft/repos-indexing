/**
 * Copyright (C) 2004-2012 Repos Mjukvara AB
 */
package se.repos.indexing.config;

import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import io.quarkus.test.common.DevServicesContext;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Named;

public abstract class IndexingDevServicesTest {

	private DevServicesContext devServices;

	@Inject
	@Named("repositem")
	Instance<SolrClient> repositemClient;

	protected SolrClient repositem;

	protected boolean requiresSvn() {
		return true;
	}

	@BeforeEach
	protected void requireManagedServices() {
		repositem = null;
		requireManagedProperty("quarkus.solr.clients.repositem.url");
		if (requiresSvn()) {
			requireManagedProperty("quarkus.svn.hostname");
			requireManagedProperty("quarkus.svn.port");
		}
		// The extension pings the core when it creates the client.
		repositem = repositemClient.get();
	}

	private void requireManagedProperty(String property) {
		String managed = devServices.devServicesProperties().get(property);
		assertTrue("No Dev Services-owned value for " + property, managed != null && !managed.isBlank());
		String configured = ConfigProvider.getConfig().getValue(property, String.class);
		assertTrue("Configured value differs from Dev Services for " + property, managed.equals(configured));
	}

	@AfterEach
	protected void clearRepositem() throws SolrServerException, IOException {
		// JUnit also runs teardown when the ownership check in setup fails.
		if (repositem != null) {
			repositem.deleteByQuery("*:*");
			repositem.commit();
		}
	}
}
