package com.vitrinevideo.engine.pkg;

import androidx.camera.video.AudioStats;
import androidx.media3.common.MimeTypes;
import com.vitrinevideo.engine.form.RenderJobSchemaConstraints;
import com.vitrinevideo.engine.interpreter.AudioProfileSpec;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: TemplatePackageLoader.kt */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\"\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00072\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0007J\"\u0010\n\u001a\u00020\u00052\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\b\u001a\u00020\u00072\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0007J\u001a\u0010\r\u001a\u00020\u00052\u0006\u0010\u000e\u001a\u00020\u00072\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0007J\u0018\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0011\u001a\u00020\u0007H\u0002J\u0010\u0010\u0012\u001a\u00020\u00072\u0006\u0010\u0013\u001a\u00020\u0007H\u0002J\u0018\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00072\u0006\u0010\u0017\u001a\u00020\u0007H\u0002J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u0007H\u0002J\u0012\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u001d\u001a\u00020\u0007H\u0002J\u0018\u0010\u001e\u001a\u00020\u00102\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020 H\u0002JN\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u00152\u0006\u0010$\u001a\u00020\u00192\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020&2\u0006\u0010(\u001a\u00020&2\b\u0010)\u001a\u0004\u0018\u00010*2\b\u0010+\u001a\u0004\u0018\u00010,2\b\u0010-\u001a\u0004\u0018\u00010\u001cH\u0002J\u0018\u0010.\u001a\u00020\u00072\u0006\u0010\u0017\u001a\u00020\u00072\u0006\u0010/\u001a\u00020&H\u0002¨\u00060"}, d2 = {"Lcom/vitrinevideo/engine/pkg/TemplatePackageLoader;", "", "<init>", "()V", "importZip", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "zipFile", "Ljava/io/File;", "storageRoot", "musicLibraryRoot", "importZipStream", "inputStream", "Ljava/io/InputStream;", "loadFromDirectory", "packageDir", "unzipSafely", "", "destDir", "resolvePackageRoot", "stagingDir", "parseAndVerifyManifest", "Lcom/vitrinevideo/engine/pkg/TemplatePackageManifest;", "manifestFile", "rootCanonical", "parseCatalogue", "Lcom/vitrinevideo/engine/pkg/TemplateCatalogueEntry;", "catalogueFile", "parseApprovalSummary", "Lcom/vitrinevideo/engine/pkg/TemplateApprovalSummary;", "validationFile", "validatePartitionAgainstTemplateSchema", "partitionJson", "Lorg/json/JSONObject;", "templateSchema", "verifyCrossFileCoherence", "manifest", "catalogue", "renderPlanTemplateId", "", "renderPlanVersion", "renderPlanAudioId", "audioProfile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "jobSchemaConstraints", "Lcom/vitrinevideo/engine/form/RenderJobSchemaConstraints;", "approvalSummary", "resolveSafe", "relPath", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TemplatePackageLoader {
    public static final TemplatePackageLoader INSTANCE = new TemplatePackageLoader();

    private TemplatePackageLoader() {
    }

    public static /* synthetic */ LoadedTemplatePackage importZip$default(TemplatePackageLoader templatePackageLoader, File file, File file2, File file3, int i, Object obj) {
        if ((i & 4) != 0) {
            file3 = null;
        }
        return templatePackageLoader.importZip(file, file2, file3);
    }

    public final LoadedTemplatePackage importZip(File zipFile, File storageRoot, File musicLibraryRoot) throws IOException {
        Intrinsics.checkNotNullParameter(zipFile, "zipFile");
        Intrinsics.checkNotNullParameter(storageRoot, "storageRoot");
        if (!zipFile.exists() || !zipFile.isFile() || zipFile.length() == 0) {
            throw new TemplatePackageException("ZIP_MISSING", "Archive ZIP introuvable ou vide: " + zipFile.getPath());
        }
        FileInputStream fileInputStream = new FileInputStream(zipFile);
        try {
            LoadedTemplatePackage loadedTemplatePackageImportZipStream = INSTANCE.importZipStream(fileInputStream, storageRoot, musicLibraryRoot);
            CloseableKt.closeFinally(fileInputStream, null);
            return loadedTemplatePackageImportZipStream;
        } finally {
        }
    }

    public static /* synthetic */ LoadedTemplatePackage importZipStream$default(TemplatePackageLoader templatePackageLoader, InputStream inputStream, File file, File file2, int i, Object obj) {
        if ((i & 4) != 0) {
            file2 = null;
        }
        return templatePackageLoader.importZipStream(inputStream, file, file2);
    }

    public final LoadedTemplatePackage importZipStream(InputStream inputStream, File storageRoot, File musicLibraryRoot) {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        Intrinsics.checkNotNullParameter(storageRoot, "storageRoot");
        storageRoot.mkdirs();
        File file = new File(storageRoot, ".staging_" + UUID.randomUUID());
        file.mkdirs();
        try {
            unzipSafely(inputStream, file);
            File fileResolvePackageRoot = resolvePackageRoot(file);
            LoadedTemplatePackage loadedTemplatePackageLoadFromDirectory = loadFromDirectory(fileResolvePackageRoot, musicLibraryRoot);
            File file2 = new File(new File(storageRoot, loadedTemplatePackageLoadFromDirectory.getTemplateId()), loadedTemplatePackageLoadFromDirectory.getVersion());
            if (file2.exists()) {
                FilesKt.deleteRecursively(file2);
            }
            File parentFile = file2.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            if (!fileResolvePackageRoot.renameTo(file2)) {
                FilesKt.copyRecursively$default(fileResolvePackageRoot, file2, true, null, 4, null);
            }
            FilesKt.deleteRecursively(file);
            return loadFromDirectory(file2, musicLibraryRoot);
        } catch (TemplatePackageException e) {
            FilesKt.deleteRecursively(file);
            throw e;
        } catch (Throwable th) {
            FilesKt.deleteRecursively(file);
            String message = th.getMessage();
            if (message == null) {
                message = "Échec import paquet ZIP";
            }
            throw new TemplatePackageException("PACKAGE_IMPORT_FAILED", message);
        }
    }

    public static /* synthetic */ LoadedTemplatePackage loadFromDirectory$default(TemplatePackageLoader templatePackageLoader, File file, File file2, int i, Object obj) {
        if ((i & 2) != 0) {
            file2 = null;
        }
        return templatePackageLoader.loadFromDirectory(file, file2);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:136:0x02f7  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x02fa  */
    /* JADX WARN: Removed duplicated region for block: B:306:0x07da  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0098  */
    /* JADX WARN: Removed duplicated region for block: B:327:0x0306 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:41:0x00bc  */
    /* JADX WARN: Removed duplicated region for block: B:54:0x00e3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.pkg.LoadedTemplatePackage loadFromDirectory(java.io.File r31, java.io.File r32) throws org.json.JSONException, java.io.IOException, java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 2154
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.pkg.TemplatePackageLoader.loadFromDirectory(java.io.File, java.io.File):com.vitrinevideo.engine.pkg.LoadedTemplatePackage");
    }

    private static final String loadFromDirectory$contractRelativePath(File file, File file2, String str) throws IOException {
        TemplatePackageLoader templatePackageLoader = INSTANCE;
        Intrinsics.checkNotNull(file);
        return StringsKt.replace$default(file2.toPath().relativize(templatePackageLoader.resolveSafe(file, str).toPath()).toString(), File.separatorChar, '/', false, 4, (Object) null);
    }

    private final void unzipSafely(InputStream inputStream, File destDir) throws IOException {
        File canonicalFile = destDir.getCanonicalFile();
        String path = canonicalFile.getPath();
        Intrinsics.checkNotNullExpressionValue(path, "getPath(...)");
        String str = StringsKt.trimEnd(path, File.separatorChar) + File.separatorChar;
        FileOutputStream zipInputStream = new ZipInputStream(new BufferedInputStream(inputStream));
        try {
            ZipInputStream zipInputStream2 = zipInputStream;
            int i = 0;
            while (true) {
                ZipEntry nextEntry = zipInputStream2.getNextEntry();
                if (nextEntry != null) {
                    i++;
                    String name = nextEntry.getName();
                    Intrinsics.checkNotNull(name);
                    if (StringsKt.contains$default((CharSequence) name, (CharSequence) "..", false, 2, (Object) null)) {
                        throw new TemplatePackageException("ZIP_SLIP", "Entrée ZIP suspecte: " + name);
                    }
                    File canonicalFile2 = new File(canonicalFile, name).getCanonicalFile();
                    if (!Intrinsics.areEqual(canonicalFile2.getPath(), canonicalFile.getPath())) {
                        String path2 = canonicalFile2.getPath();
                        Intrinsics.checkNotNullExpressionValue(path2, "getPath(...)");
                        if (!StringsKt.startsWith$default(path2, str, false, 2, (Object) null)) {
                            throw new TemplatePackageException("ZIP_SLIP", "Évasion ZIP interdite: " + name);
                        }
                    }
                    if (nextEntry.isDirectory()) {
                        canonicalFile2.mkdirs();
                    } else {
                        File parentFile = canonicalFile2.getParentFile();
                        if (parentFile != null) {
                            parentFile.mkdirs();
                        }
                        zipInputStream = new FileOutputStream(canonicalFile2);
                        try {
                            FileOutputStream fileOutputStream = zipInputStream;
                            byte[] bArr = new byte[16384];
                            while (true) {
                                int i2 = zipInputStream2.read(bArr);
                                if (i2 <= 0) {
                                    break;
                                } else {
                                    fileOutputStream.write(bArr, 0, i2);
                                }
                            }
                            Unit unit = Unit.INSTANCE;
                            CloseableKt.closeFinally(zipInputStream, null);
                        } finally {
                        }
                    }
                    zipInputStream2.closeEntry();
                } else {
                    Unit unit2 = Unit.INSTANCE;
                    CloseableKt.closeFinally(zipInputStream, null);
                    if (i == 0) {
                        throw new TemplatePackageException("ZIP_EMPTY", "Archive ZIP vide ou corrompue");
                    }
                    return;
                }
            }
        } finally {
        }
    }

    private final File resolvePackageRoot(File stagingDir) {
        if (new File(stagingDir, "MANIFEST.json").exists()) {
            return stagingDir;
        }
        File[] fileArrListFiles = stagingDir.listFiles();
        ArrayList arrayListEmptyList = null;
        if (fileArrListFiles != null) {
            ArrayList arrayList = new ArrayList();
            for (File file : fileArrListFiles) {
                if (file.isDirectory()) {
                    String name = file.getName();
                    Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                    if (!StringsKt.startsWith$default(name, ".", false, 2, (Object) null)) {
                        arrayList.add(file);
                    }
                }
            }
            arrayListEmptyList = arrayList;
        }
        if (arrayListEmptyList == null) {
            arrayListEmptyList = CollectionsKt.emptyList();
        }
        if (arrayListEmptyList.size() != 1 || !new File((File) arrayListEmptyList.get(0), "MANIFEST.json").exists()) {
            return stagingDir;
        }
        Object obj = arrayListEmptyList.get(0);
        Intrinsics.checkNotNullExpressionValue(obj, "get(...)");
        return (File) obj;
    }

    private final TemplatePackageManifest parseAndVerifyManifest(File manifestFile, File rootCanonical) throws JSONException, IOException {
        String str;
        try {
            JSONObject jSONObject = new JSONObject(FilesKt.readText$default(manifestFile, null, 1, null));
            String strOptString = jSONObject.optString("schema_version", "1.0.0");
            String strOptString2 = jSONObject.optString("template_id", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            String string = StringsKt.trim((CharSequence) strOptString2).toString();
            String strOptString3 = jSONObject.optString("version", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            String string2 = StringsKt.trim((CharSequence) strOptString3).toString();
            if (string.length() <= 0 || string2.length() <= 0) {
                str = "";
            } else {
                str = string + "-" + string2;
            }
            String strOptString4 = jSONObject.optString("package_id", str);
            Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
            String string3 = StringsKt.trim((CharSequence) strOptString4).toString();
            String strOptString5 = jSONObject.optString("genere_le", "");
            if (string2.length() == 0) {
                throw new TemplatePackageException("MANIFEST_MISSING_VERSION", "Champ 'version' absent de MANIFEST.json");
            }
            ArrayList arrayList = new ArrayList();
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("files");
            if (jSONArrayOptJSONArray == null && (jSONArrayOptJSONArray = jSONObject.optJSONArray("fichiers")) == null) {
                throw new TemplatePackageException("MANIFEST_MISSING_FILES", "Tableau 'files'/'fichiers' absent de MANIFEST.json");
            }
            int length = jSONArrayOptJSONArray.length();
            int i = 0;
            while (i < length) {
                JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                String strOptString6 = jSONObject2.optString("path", "");
                if (StringsKt.isBlank(strOptString6)) {
                    strOptString6 = jSONObject2.getString("chemin");
                }
                String str2 = strOptString6;
                String string4 = jSONObject2.getString("sha256");
                long jOptLong = jSONObject2.optLong("bytes", -1L);
                Intrinsics.checkNotNull(str2);
                File fileResolveSafe = resolveSafe(rootCanonical, str2);
                if (!fileResolveSafe.exists() || !fileResolveSafe.isFile()) {
                    throw new TemplatePackageException("MANIFEST_FILE_MISSING", "Fichier manquant dans le paquet: " + str2);
                }
                if (jOptLong >= 0 && fileResolveSafe.length() != jOptLong) {
                    throw new TemplatePackageException("MANIFEST_SIZE_MISMATCH", "Taille invalide pour " + str2 + " (attendu=" + jOptLong + ", réel=" + fileResolveSafe.length() + ")");
                }
                int i2 = length;
                if (!StringsKt.equals(PreFlightValidator.INSTANCE.sha256File(fileResolveSafe), string4, true)) {
                    throw new TemplatePackageException("MANIFEST_SHA_MISMATCH", "Empreinte SHA-256 invalide pour " + str2);
                }
                Intrinsics.checkNotNull(string4);
                arrayList.add(new TemplateManifestFileEntry(str2, string4, jOptLong));
                i++;
                length = i2;
            }
            Intrinsics.checkNotNull(strOptString);
            Intrinsics.checkNotNull(strOptString5);
            return new TemplatePackageManifest(strOptString, string3, string2, strOptString5, arrayList);
        } catch (Throwable th) {
            throw new TemplatePackageException("MANIFEST_INVALID_JSON", "MANIFEST.json illisible: " + th.getMessage());
        }
    }

    private final TemplateCatalogueEntry parseCatalogue(File catalogueFile) throws JSONException {
        try {
            JSONObject jSONObject = new JSONObject(FilesKt.readText$default(catalogueFile, null, 1, null));
            if (jSONObject.has("entries")) {
                JSONArray jSONArray = jSONObject.getJSONArray("entries");
                if (jSONArray.length() == 0) {
                    throw new TemplatePackageException("CATALOGUE_EMPTY", "Catalogue sans aucune entrée");
                }
                jSONObject = jSONArray.getJSONObject(0);
            } else if (jSONObject.has("templates")) {
                JSONArray jSONArray2 = jSONObject.getJSONArray("templates");
                if (jSONArray2.length() == 0) {
                    throw new TemplatePackageException("CATALOGUE_EMPTY", "Catalogue sans aucun gabarit");
                }
                jSONObject = jSONArray2.getJSONObject(0);
            }
            String strOptString = jSONObject.optString("template_id", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String string = StringsKt.trim((CharSequence) strOptString).toString();
            String strOptString2 = jSONObject.optString("version", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            String string2 = StringsKt.trim((CharSequence) strOptString2).toString();
            if (string.length() == 0 || string2.length() == 0) {
                throw new TemplatePackageException("CATALOGUE_MISSING_ID_OR_VERSION", "template_id ou version absent du catalogue");
            }
            String strOptString3 = jSONObject.optString("titre", string);
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            String strOptString4 = jSONObject.optString("secteur", "");
            Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
            String strOptString5 = jSONObject.optString("statut", "");
            Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
            double dOptDouble = jSONObject.optDouble("duree_s", AudioStats.AUDIO_AMPLITUDE_NONE);
            String strOptString6 = jSONObject.optString("format", "");
            Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
            String strOptString7 = jSONObject.optString("contrat", "montage/partition.json");
            Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
            String strOptString8 = jSONObject.optString(MimeTypes.BASE_TYPE_AUDIO, "audio/profil.json");
            Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
            String strOptString9 = jSONObject.optString("formulaire", "form/questions.json");
            Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
            String strOptString10 = jSONObject.optString("cartes", "capture-guide/ecrans.json");
            Intrinsics.checkNotNullExpressionValue(strOptString10, "optString(...)");
            String strOptString11 = jSONObject.optString("schema_job", "schemas/render-job.json");
            Intrinsics.checkNotNullExpressionValue(strOptString11, "optString(...)");
            String strOptString12 = jSONObject.optString("validation", "approvals/validation.json");
            Intrinsics.checkNotNullExpressionValue(strOptString12, "optString(...)");
            return new TemplateCatalogueEntry(string, string2, strOptString3, strOptString4, strOptString5, dOptDouble, strOptString6, strOptString7, strOptString8, strOptString9, strOptString10, strOptString11, strOptString12, null, null, 24576, null);
        } catch (Throwable th) {
            throw new TemplatePackageException("CATALOGUE_INVALID_JSON", "catalogue.json invalide: " + th.getMessage());
        }
    }

    private final TemplateApprovalSummary parseApprovalSummary(File validationFile) {
        Object objM792constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            TemplatePackageLoader templatePackageLoader = this;
            objM792constructorimpl = Result.m792constructorimpl(new JSONObject(FilesKt.readText$default(validationFile, null, 1, null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = null;
        }
        JSONObject jSONObject = (JSONObject) objM792constructorimpl;
        if (jSONObject == null) {
            return null;
        }
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("pistes_musicales");
        if (jSONArrayOptJSONArray == null) {
            jSONArrayOptJSONArray = new JSONArray();
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(jSONArrayOptJSONArray.getInt(((IntIterator) it).nextInt())));
        }
        ArrayList arrayList2 = arrayList;
        String strOptString = jSONObject.optString("template_id", "");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String strOptString2 = jSONObject.optString("version", "");
        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
        String strOptString3 = jSONObject.optString("decision", jSONObject.optString("statut", ""));
        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
        String strOptString4 = jSONObject.optString("master_sha256", jSONObject.optString("resultat_sha256", ""));
        return new TemplateApprovalSummary(strOptString, strOptString2, strOptString3, StringsKt.isBlank(strOptString4) ? null : strOptString4, arrayList2);
    }

    private final void validatePartitionAgainstTemplateSchema(JSONObject partitionJson, JSONObject templateSchema) throws JSONException {
        JSONArray jSONArrayOptJSONArray = templateSchema.optJSONArray("required");
        if (jSONArrayOptJSONArray == null) {
            return;
        }
        int length = jSONArrayOptJSONArray.length();
        for (int i = 0; i < length; i++) {
            String string = jSONArrayOptJSONArray.getString(i);
            if (!partitionJson.has(string)) {
                throw new TemplatePackageException("TEMPLATE_SCHEMA_VIOLATION", "Champ requis par schemas/template.json absent de partition.json: " + string);
            }
        }
    }

    private final void verifyCrossFileCoherence(TemplatePackageManifest manifest, TemplateCatalogueEntry catalogue, String renderPlanTemplateId, String renderPlanVersion, String renderPlanAudioId, AudioProfileSpec audioProfile, RenderJobSchemaConstraints jobSchemaConstraints, TemplateApprovalSummary approvalSummary) {
        if (!Intrinsics.areEqual(manifest.getVersion(), catalogue.getVersion())) {
            throw new TemplatePackageException("VERSION_MISMATCH", "Version MANIFEST (" + manifest.getVersion() + ") != catalogue (" + catalogue.getVersion() + ")");
        }
        if (!Intrinsics.areEqual(catalogue.getTemplateId(), renderPlanTemplateId)) {
            throw new TemplatePackageException("TEMPLATE_ID_MISMATCH", "template_id catalogue (" + catalogue.getTemplateId() + ") != partition (" + renderPlanTemplateId + ")");
        }
        if (!Intrinsics.areEqual(catalogue.getVersion(), renderPlanVersion)) {
            throw new TemplatePackageException("VERSION_MISMATCH", "Version catalogue (" + catalogue.getVersion() + ") != partition (" + renderPlanVersion + ")");
        }
        if (manifest.getPackageId().length() > 0) {
            String str = catalogue.getTemplateId() + "-" + catalogue.getVersion();
            if (!Intrinsics.areEqual(manifest.getPackageId(), str) && !StringsKt.startsWith$default(manifest.getPackageId(), catalogue.getTemplateId(), false, 2, (Object) null)) {
                throw new TemplatePackageException("PACKAGE_ID_MISMATCH", "package_id MANIFEST (" + manifest.getPackageId() + ") incohérent avec " + str);
            }
        }
        if (audioProfile != null) {
            if (!Intrinsics.areEqual(audioProfile.getVersion(), catalogue.getVersion())) {
                throw new TemplatePackageException("AUDIO_VERSION_MISMATCH", "Version audio (" + audioProfile.getVersion() + ") != catalogue (" + catalogue.getVersion() + ")");
            }
            if (renderPlanAudioId.length() > 0 && !Intrinsics.areEqual(audioProfile.getId(), renderPlanAudioId)) {
                throw new TemplatePackageException("AUDIO_ID_MISMATCH", "ID profil audio (" + audioProfile.getId() + ") != partition (" + renderPlanAudioId + ")");
            }
        }
        if (jobSchemaConstraints != null) {
            String expectedTemplateId = jobSchemaConstraints.getExpectedTemplateId();
            if (expectedTemplateId != null && !Intrinsics.areEqual(expectedTemplateId, catalogue.getTemplateId())) {
                throw new TemplatePackageException("JOB_SCHEMA_TEMPLATE_MISMATCH", "template_id schema_job (" + expectedTemplateId + ") != catalogue (" + catalogue.getTemplateId() + ")");
            }
            String expectedTemplateVersion = jobSchemaConstraints.getExpectedTemplateVersion();
            if (expectedTemplateVersion != null && !Intrinsics.areEqual(expectedTemplateVersion, catalogue.getVersion())) {
                throw new TemplatePackageException("JOB_SCHEMA_VERSION_MISMATCH", "version schema_job (" + expectedTemplateVersion + ") != catalogue (" + catalogue.getVersion() + ")");
            }
        }
        if (approvalSummary != null) {
            if (approvalSummary.getTemplateId().length() > 0 && !Intrinsics.areEqual(approvalSummary.getTemplateId(), catalogue.getTemplateId())) {
                throw new TemplatePackageException("APPROVAL_TEMPLATE_MISMATCH", "template_id validation (" + approvalSummary.getTemplateId() + ") != catalogue (" + catalogue.getTemplateId() + ")");
            }
            if (approvalSummary.getVersion().length() <= 0 || Intrinsics.areEqual(approvalSummary.getVersion(), catalogue.getVersion())) {
                return;
            }
            throw new TemplatePackageException("APPROVAL_VERSION_MISMATCH", "version validation (" + approvalSummary.getVersion() + ") != catalogue (" + catalogue.getVersion() + ")");
        }
    }

    private final File resolveSafe(File rootCanonical, String relPath) throws IOException {
        String str = relPath;
        if (StringsKt.isBlank(str) || new File(relPath).isAbsolute() || StringsKt.contains$default((CharSequence) str, (CharSequence) "..", false, 2, (Object) null)) {
            throw new TemplatePackageException("UNSAFE_PATH", "Chemin relatif invalide: " + relPath);
        }
        File canonicalFile = new File(rootCanonical, relPath).getCanonicalFile();
        String path = rootCanonical.getPath();
        Intrinsics.checkNotNullExpressionValue(path, "getPath(...)");
        String str2 = StringsKt.trimEnd(path, File.separatorChar) + File.separatorChar;
        if (!Intrinsics.areEqual(canonicalFile.getPath(), rootCanonical.getPath())) {
            String path2 = canonicalFile.getPath();
            Intrinsics.checkNotNullExpressionValue(path2, "getPath(...)");
            if (!StringsKt.startsWith$default(path2, str2, false, 2, (Object) null)) {
                throw new TemplatePackageException("UNSAFE_PATH", "Évasion de répertoire détectée: " + relPath);
            }
        }
        Intrinsics.checkNotNull(canonicalFile);
        return canonicalFile;
    }
}
