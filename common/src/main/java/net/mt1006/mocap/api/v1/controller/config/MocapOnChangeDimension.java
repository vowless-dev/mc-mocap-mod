package net.mt1006.mocap.api.v1.controller.config;

public enum MocapOnChangeDimension
{
	NOTHING,
	END_RECORDING,
	SPLIT_RECORDING,

	/**
	 * Recording is continued, it's saved as a scene with a separate recording for each dimension.
	 * Works like {@code END_RECORDING} for recordings started with API.
	 */
	CONTINUE_RECORDING
}
