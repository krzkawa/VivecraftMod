package org.vivecraft.client_vr.extensions;

public interface MultiviewPassExtension {
    /**
     * makes this pass use the multiview variants of all pipelines, needed when it draws to a layered target
     */
    void vivecraft$enableMultiview();
}
