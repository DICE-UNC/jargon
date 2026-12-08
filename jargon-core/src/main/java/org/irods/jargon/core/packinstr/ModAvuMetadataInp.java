/**
 *
 */
package org.irods.jargon.core.packinstr;

import java.util.ArrayList;
import java.util.List;

import org.irods.jargon.core.exception.JargonException;
import org.irods.jargon.core.pub.domain.AvuData;

/**
 * Translation of a ModifyAvuMetadataInp operation into XML protocol format.
 *
 * @author Mike Conway - DICE (www.irods.org)
 *
 */
public class ModAvuMetadataInp extends AbstractIRODSPackingInstruction {

	public static final String PI_TAG = "ModAVUMetadataInp_PI";
	public static final String ARG_PREFIX = "arg";

	public static final int MOD_AVU_API_NBR = 706;
	
	public static final String ADMIN_KW = "irodsAdmin";

	/**
	 * Type of metadata to be modified
	 *
	 */
	public enum MetadataTargetType {
		RESOURCE, USER, COLLECTION, DATA_OBJECT
	}

	/**
	 * Modify action
	 */
	public enum ActionType {
		ADD, REMOVE, MOD, SET
	}

	private final String targetIdentifier;
	private final MetadataTargetType metadataTargetType;
	private final AvuData avuData;
	private final AvuData newAvuData;
	private final ActionType actionType;
	private boolean adminFlag;
	private boolean useWildcardRemove = false;
	
	/**
	 * Create an instance of the packing instruction.
	 * 
	 * Supports all use-cases.
	 * 
	 * @param targetIdentifier   The absolute logical path to the entity.
	 * @param metadataTargetType The entity type.
	 * @param avuData            An AVU. Depends on the operation.
	 * @param newAvuData         An AVU. Depends on the operation. Set to null if
	 *                           unused.
	 * @param actionType         The AVU operation.
	 * @param adminFlag          Execute operation using rodsadmin privileges.
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instance(final String targetIdentifier,
			final MetadataTargetType metadataTargetType, final AvuData avuData, final AvuData newAvuData,
			final ActionType actionType, boolean adminFlag) {
		return new ModAvuMetadataInp(targetIdentifier, metadataTargetType, avuData, newAvuData, actionType, adminFlag);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a
	 * collection.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForAddCollectionMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.COLLECTION, avuData, null, ActionType.ADD);

	}

	/**
	 * Create an instance of the packing instruction that will set the AVU to a
	 * resource using 'set' semantics versus 'add' semantics. Only works for later
	 * versions of iRODS.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForSetCollectionMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.COLLECTION, avuData, null, ActionType.SET);
	}

	/**
	 * Create an instance of the packing instruction that will modify the AVU on a
	 * collection.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @param newAvuData
	 *            {@link AvuData} with updated values
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForModifyCollectionMetadata(final String targetIdentifier,
			final AvuData avuData, final AvuData newAvuData) {

		if (newAvuData == null) {
			throw new IllegalArgumentException("Null newAvuData");
		}

		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.COLLECTION, avuData, newAvuData,
				ActionType.MOD);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a
	 * collection.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForDeleteCollectionMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.COLLECTION, avuData, null, ActionType.REMOVE);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a data
	 * object.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to add
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForAddDataObjectMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.DATA_OBJECT, avuData, null, ActionType.ADD);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a data
	 * object.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to set
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForSetDataObjectMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.DATA_OBJECT, avuData, null, ActionType.SET);
	}

	/**
	 * Create an instance of the packing instruction that will modify the AVU on a
	 * data object.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @param newAvuData
	 *            {@link AvuData} with updated values
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForModifyDataObjectMetadata(final String targetIdentifier,
			final AvuData avuData, final AvuData newAvuData) {

		if (newAvuData == null) {
			throw new IllegalArgumentException("Null newAvuData");
		}

		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.DATA_OBJECT, avuData, newAvuData,
				ActionType.MOD);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a data
	 * object.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to delete
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForDeleteDataObjectMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.DATA_OBJECT, avuData, null,
				ActionType.REMOVE);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a
	 * resource.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to add
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForAddResourceMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.RESOURCE, avuData, null, ActionType.ADD);
	}

	/**
	 * Create an instance of the packing instruction that will set the AVU to a
	 * resource.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to set
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForSetResourceMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.RESOURCE, avuData, null, ActionType.SET);
	}

	/**
	 * Create an instance of the packing instruction that will modify the AVU on a
	 * resource.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @param newAvuData
	 *            {@link AvuData} with updated values
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForModifyResourceMetadata(final String targetIdentifier,
			final AvuData avuData, final AvuData newAvuData) {

		if (newAvuData == null) {
			throw new IllegalArgumentException("Null newAvuData");
		}

		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.RESOURCE, avuData, newAvuData,
				ActionType.MOD);
	}

	/**
	 * Create an instance of the packing instruction that will remove the AVU from a
	 * resource .
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForDeleteResourceMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.RESOURCE, avuData, null, ActionType.REMOVE);
	}

	/**
	 * Create an instance of the packing instruction that will add the AVU to a
	 * user.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to add
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForAddUserMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.USER, avuData, null, ActionType.ADD);
	}

	/**
	 * Create an instance of the packing instruction that will set the AVU on a
	 * user.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to set
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForSetUserMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.USER, avuData, null, ActionType.SET);
	}

	/**
	 * Create an instance of the packing instruction that will modify the AVU on a
	 * user.
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to modify
	 * @param newAvuData
	 *            {@link AvuData} with updated values
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForModifyUserMetadata(final String targetIdentifier,
			final AvuData avuData, final AvuData newAvuData) {

		if (newAvuData == null) {
			throw new IllegalArgumentException("Null newAvuData");
		}

		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.USER, avuData, newAvuData, ActionType.MOD);
	}

	/**
	 * Create an instance of the packing instruction that will remove the AVU from a
	 * user .
	 *
	 * @param targetIdentifier
	 *            {@code String} with the path or unique name of the object to which
	 *            the metadata will be added
	 * @param avuData
	 *            {@link AvuData} to delete
	 * @return {@link ModAvuMetadataInp}
	 */
	public static final ModAvuMetadataInp instanceForDeleteUserMetadata(final String targetIdentifier,
			final AvuData avuData) {
		return new ModAvuMetadataInp(targetIdentifier, MetadataTargetType.USER, avuData, null, ActionType.REMOVE);
	}

	private ModAvuMetadataInp(final String targetIdentifier, final MetadataTargetType metadataTargetType,
			final AvuData avuData, final AvuData newAvuData, final ActionType actionType) {
		this(targetIdentifier, metadataTargetType, avuData, newAvuData, actionType, false);
	}

	private ModAvuMetadataInp(final String targetIdentifier, final MetadataTargetType metadataTargetType,
			final AvuData avuData, final AvuData newAvuData, final ActionType actionType, final boolean adminFlag) {
		super();

		if (targetIdentifier == null || targetIdentifier.isEmpty()) {
			throw new IllegalArgumentException("null or empty target identifier");
		}

		if (metadataTargetType == null) {
			throw new IllegalArgumentException("metadataTargetType is null");
		}

		if (avuData == null) {
			throw new IllegalArgumentException("null or missing avuData");
		}

		if (actionType == null) {
			throw new IllegalArgumentException("null action type");
		}

		this.targetIdentifier = targetIdentifier;
		this.metadataTargetType = metadataTargetType;
		this.avuData = avuData;
		this.actionType = actionType;
		this.newAvuData = newAvuData;
		this.adminFlag = adminFlag;

		setApiNumber(MOD_AVU_API_NBR);

	}

	@Override
	public Tag getTagValue() throws JargonException {

		List<String> argList = new ArrayList<String>();
		Tag message = new Tag(PI_TAG);

		if (actionType == ActionType.ADD) {
			argList.add("add");
		} else if (actionType == ActionType.REMOVE) {
			// iRODS 5.0.0 removed the wildcard operations (including rmw) from the
			// ModAVUMetadata API. Older servers can still be sent rmw if requested.
			argList.add(useWildcardRemove ? "rmw" : "rm");
		} else if (actionType == ActionType.MOD) {
			argList.add("mod");
		} else if (actionType == ActionType.SET) {
			argList.add("set");
		}

		if (metadataTargetType == MetadataTargetType.COLLECTION) {
			argList.add("-C");
		} else if (metadataTargetType == MetadataTargetType.DATA_OBJECT) {
			argList.add("-d");
		} else if (metadataTargetType == MetadataTargetType.RESOURCE) {
			argList.add("-R");
		} else if (metadataTargetType == MetadataTargetType.USER) {
			argList.add("-u");
		} else {
			throw new JargonException("metadata target type is not currently supported:" + metadataTargetType);
		}

		argList.add(targetIdentifier);

		// add the AVU elements

		argList.add(avuData.getAttribute());
		argList.add(avuData.getValue());
		if (!avuData.getUnit().isEmpty()) {
			argList.add(avuData.getUnit());
		}

		if (actionType == ActionType.MOD) {
			StringBuilder sb = new StringBuilder();
			// attrib
			sb.append("n:");
			sb.append(newAvuData.getAttribute());
			argList.add(sb.toString());
			// value
			sb = new StringBuilder();
			sb.append("v:");
			sb.append(newAvuData.getValue());
			argList.add(sb.toString());
			// unit
			sb = new StringBuilder();
			sb.append("u:");
			sb.append(newAvuData.getUnit());
			argList.add(sb.toString());

		}

		StringBuilder argBuilder;
		String val = "";
		for (int i = 0; i < 10; i++) {
			argBuilder = new StringBuilder(ARG_PREFIX);
			argBuilder.append(i);
			val = "";
			if (i < argList.size()) {
				val = argList.get(i);
			}
			message.addTag(argBuilder.toString(), val);
		}
		
		List<KeyValuePair> kvps = new ArrayList<KeyValuePair>();
		
		if (adminFlag) {
			kvps.add(KeyValuePair.instance(ADMIN_KW, ""));
		}

		message.addTag(super.createKeyValueTag(kvps));

		// take the arg list and compact the params

		return message;

	}

	public String getTargetIdentifier() {
		return targetIdentifier;
	}

	public MetadataTargetType getMetadataTargetType() {
		return metadataTargetType;
	}

	public AvuData getAvuData() {
		return avuData;
	}

	public ActionType getActionType() {
		return actionType;
	}

	public AvuData getNewAvuData() {
		return newAvuData;
	}
	
	public boolean isAdminFlagEnabled() {
		return adminFlag;
	}

	/**
	 * Indicates whether a remove operation is sent as the wildcard form
	 * ({@code rmw}) instead of the exact-match form ({@code rm}).
	 *
	 * @return {@code boolean}
	 */
	public boolean isUseWildcardRemove() {
		return useWildcardRemove;
	}

	/**
	 * Send a remove operation as the wildcard form ({@code rmw}) instead of the
	 * exact-match form ({@code rm}). Only applies when the action type is
	 * {@link ActionType#REMOVE}. iRODS 5.0.0 and later reject {@code rmw}, so this
	 * should only be enabled for older servers. Defaults to {@code false}.
	 *
	 * @param useWildcardRemove {@code boolean}
	 */
	public void setUseWildcardRemove(final boolean useWildcardRemove) {
		this.useWildcardRemove = useWildcardRemove;
	}

}