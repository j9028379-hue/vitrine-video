package com.vitrinevideo.engine.pkg;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: TemplateRegistry.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0003J\u000e\u0010\t\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u000bJ\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00070\rJ\u001c\u0010\u000e\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u000f\u001a\u00020\u00102\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u0010J\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00070\r2\u0006\u0010\u0013\u001a\u00020\u0010R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/vitrinevideo/engine/pkg/TemplateRegistry;", "", "storageRoot", "Ljava/io/File;", "<init>", "(Ljava/io/File;)V", "installZip", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "zipFile", "installZipStream", "inputStream", "Ljava/io/InputStream;", "listInstalled", "", "get", "templateId", "", "version", "findBySector", "sector", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TemplateRegistry {
    private final File storageRoot;

    public TemplateRegistry(File storageRoot) {
        Intrinsics.checkNotNullParameter(storageRoot, "storageRoot");
        this.storageRoot = storageRoot;
    }

    public final LoadedTemplatePackage installZip(File zipFile) {
        Intrinsics.checkNotNullParameter(zipFile, "zipFile");
        return TemplatePackageLoader.importZip$default(TemplatePackageLoader.INSTANCE, zipFile, this.storageRoot, null, 4, null);
    }

    public final LoadedTemplatePackage installZipStream(InputStream inputStream) {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        return TemplatePackageLoader.importZipStream$default(TemplatePackageLoader.INSTANCE, inputStream, this.storageRoot, null, 4, null);
    }

    public final List<LoadedTemplatePackage> listInstalled() {
        ArrayList arrayListEmptyList;
        ArrayList arrayListEmptyList2;
        if (!this.storageRoot.exists() || !this.storageRoot.isDirectory()) {
            return CollectionsKt.emptyList();
        }
        ArrayList arrayList = new ArrayList();
        File[] fileArrListFiles = this.storageRoot.listFiles();
        if (fileArrListFiles != null) {
            ArrayList arrayList2 = new ArrayList();
            for (File file : fileArrListFiles) {
                if (file.isDirectory()) {
                    String name = file.getName();
                    Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                    if (!StringsKt.startsWith$default(name, ".", false, 2, (Object) null)) {
                        arrayList2.add(file);
                    }
                }
            }
            arrayListEmptyList = arrayList2;
        } else {
            arrayListEmptyList = null;
        }
        if (arrayListEmptyList == null) {
            arrayListEmptyList = CollectionsKt.emptyList();
        }
        Iterator it = CollectionsKt.sortedWith(arrayListEmptyList, new Comparator() { // from class: com.vitrinevideo.engine.pkg.TemplateRegistry$listInstalled$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(T t, T t2) {
                return ComparisonsKt.compareValues(((File) t).getName(), ((File) t2).getName());
            }
        }).iterator();
        while (it.hasNext()) {
            File[] fileArrListFiles2 = ((File) it.next()).listFiles();
            if (fileArrListFiles2 != null) {
                ArrayList arrayList3 = new ArrayList();
                for (File file2 : fileArrListFiles2) {
                    if (file2.isDirectory()) {
                        String name2 = file2.getName();
                        Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
                        if (!StringsKt.startsWith$default(name2, ".", false, 2, (Object) null)) {
                            arrayList3.add(file2);
                        }
                    }
                }
                arrayListEmptyList2 = arrayList3;
            } else {
                arrayListEmptyList2 = null;
            }
            if (arrayListEmptyList2 == null) {
                arrayListEmptyList2 = CollectionsKt.emptyList();
            }
            for (File file3 : CollectionsKt.sortedWith(arrayListEmptyList2, new Comparator() { // from class: com.vitrinevideo.engine.pkg.TemplateRegistry$listInstalled$$inlined$sortedBy$2
                /* JADX WARN: Multi-variable type inference failed */
                @Override // java.util.Comparator
                public final int compare(T t, T t2) {
                    return ComparisonsKt.compareValues(((File) t).getName(), ((File) t2).getName());
                }
            })) {
                if (new File(file3, "MANIFEST.json").exists()) {
                    TemplatePackageLoader templatePackageLoader = TemplatePackageLoader.INSTANCE;
                    Intrinsics.checkNotNull(file3);
                    arrayList.add(TemplatePackageLoader.loadFromDirectory$default(templatePackageLoader, file3, null, 2, null));
                }
            }
        }
        return arrayList;
    }

    public static /* synthetic */ LoadedTemplatePackage get$default(TemplateRegistry templateRegistry, String str, String str2, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = null;
        }
        return templateRegistry.get(str, str2);
    }

    public final LoadedTemplatePackage get(String templateId, String version) {
        Object next;
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        List<LoadedTemplatePackage> listListInstalled = listInstalled();
        ArrayList arrayList = new ArrayList();
        for (Object obj : listListInstalled) {
            if (Intrinsics.areEqual(((LoadedTemplatePackage) obj).getTemplateId(), templateId)) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        if (version == null) {
            return (LoadedTemplatePackage) CollectionsKt.lastOrNull((List) arrayList2);
        }
        Iterator it = arrayList2.iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            if (Intrinsics.areEqual(((LoadedTemplatePackage) next).getVersion(), version)) {
                break;
            }
        }
        return (LoadedTemplatePackage) next;
    }

    public final List<LoadedTemplatePackage> findBySector(String sector) {
        Intrinsics.checkNotNullParameter(sector, "sector");
        List<LoadedTemplatePackage> listListInstalled = listInstalled();
        ArrayList arrayList = new ArrayList();
        for (Object obj : listListInstalled) {
            if (StringsKt.equals(((LoadedTemplatePackage) obj).getSector(), sector, true)) {
                arrayList.add(obj);
            }
        }
        return arrayList;
    }
}
