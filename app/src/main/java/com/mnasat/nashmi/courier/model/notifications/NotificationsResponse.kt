package com.mnasat.nashmi.repo.remote.retrofit.dto.Notifications

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem

class NotificationsResponse {
	@SerializedName("status")
	val status: String = ""

	@SerializedName("message")
	val message: String = ""

	@SerializedName("response")
	val response: Response = Response()

	inner class Response {
		@SerializedName("pageIndex")
		val pageIndex: Int = 0

		@SerializedName("totalPages")
		val totalPages: Int = 0

		@SerializedName("totalCount")
		val totalCount: Int = 0

		@SerializedName("hasPreviousPage")
		val hasPreviousPage: Boolean = false

		@SerializedName("hasNextPage")
		val hasNextPage: Boolean = true

		@SerializedName("items")
		val items: MutableList<NotificationsItem> = mutableListOf()



	}


}