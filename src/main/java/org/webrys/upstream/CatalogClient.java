package org.webrys.upstream;

import org.webrys.upstream.model.CatalogInfo;

public interface CatalogClient {
    CatalogInfo getCatalog(String productId, String market);
}
