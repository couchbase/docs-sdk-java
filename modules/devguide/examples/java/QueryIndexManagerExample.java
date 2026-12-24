/*
 * Copyright (c) 2022 Couchbase, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

import java.time.Duration;
import java.util.Arrays;
import com.couchbase.client.core.error.IndexExistsException;
import com.couchbase.client.java.Cluster;
import com.couchbase.client.java.Collection;
import com.couchbase.client.java.manager.query.CollectionQueryIndexManager;
import com.couchbase.client.java.manager.query.CreatePrimaryQueryIndexOptions;
import com.couchbase.client.java.manager.query.CreateQueryIndexOptions;

public class QueryIndexManagerExample {

	public static void main(String... args) {
		// tag::creating-index-mgr[]
		Cluster cluster = Cluster.connect("localhost", "Administrator", "password");
		Collection collection = cluster.bucket("travel-sample")
				.scope("tenant_agent_01")
				.collection("users");
		CollectionQueryIndexManager queryIndexMgr = collection.queryIndexes();
		// end::creating-index-mgr[]

		{
			System.out.println("[primary]");

			// tag::primary[]
			CreatePrimaryQueryIndexOptions opts = CreatePrimaryQueryIndexOptions.createPrimaryQueryIndexOptions()
					// Set this if you wish to use a custom name
					// .indexName("custom_name") 
					.ignoreIfExists(true);

			queryIndexMgr.createPrimaryIndex(opts);
			// end::primary[]
		}

		{
			System.out.println("[secondary]");

			// tag::secondary[]
			try {
				queryIndexMgr.createIndex("tenant_agent_01_users_email", Arrays.asList("preferred_email"));
			} catch (IndexExistsException e) {
				System.out.println("Index already exists");
			}
			// end::secondary[]
		}

		{
			System.out.println("[defer-indexes]");

			// tag::defer-indexes[]
			try {
				// Create a deferred index
				CreateQueryIndexOptions createOpts = CreateQueryIndexOptions.createQueryIndexOptions()
						.deferred(true);

				queryIndexMgr.createIndex("tenant_agent_01_users_phone",
						Arrays.asList("preferred_phone"), createOpts);

				// Build any deferred indexes within `travel-sample`.tenant_agent_01.users
				queryIndexMgr.buildDeferredIndexes();

				// Wait for indexes to come online
				queryIndexMgr.watchIndexes(Arrays.asList("tenant_agent_01_users_phone"), Duration.ofSeconds(60));

			} catch (IndexExistsException e) {
				System.out.println("Index already exists");
			}
			// end::defer-indexes[]
		}

		{
			System.out.println("[drop-primary-or-secondary-index]");

			// tag::drop-primary-or-secondary-index[]
			// Drop a primary index
			queryIndexMgr.dropPrimaryIndex();

			// Drop a secondary index
			queryIndexMgr.dropIndex("tenant_agent_01_users_email");
			// end::drop-primary-or-secondary-index[]
		}
	}
}
