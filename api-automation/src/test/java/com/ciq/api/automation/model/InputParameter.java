package com.ciq.api.automation.model;

public class InputParameter {

	private String envType;
	private String clientId;
	private String clientSecret;
	private String subscriptionId;
	private String projectId;
	private String apiKey;
	private String baseURL;

	/**
	 * Constructor
	 * @param envType
	 * @param clientId
	 * @param clientSecret
	 * @param subscriptionId
	 * @param projectId
	 * @param apiKey
	 */
	public InputParameter(String envType, String clientId, String clientSecret, String subscriptionId, String projectId,
			String apiKey) {
		super();
		this.envType = envType;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
		this.subscriptionId = subscriptionId;
		this.projectId = projectId;
		this.apiKey = apiKey;
	}

	public String getClientId() {
		return clientId;
	}
	public void setClientId(String clientId) {
		this.clientId = clientId;
	}
	public String getClientSecret() {
		return clientSecret;
	}
	public void setClientSecret(String clientSecret) {
		this.clientSecret = clientSecret;
	}
	public String getSubscriptionId() {
		return subscriptionId;
	}
	public void setSubscriptionId(String subscriptionId) {
		this.subscriptionId = subscriptionId;
	}
	public String getProjectId() {
		return projectId;
	}
	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}
	public String getApiKey() {
		return apiKey;
	}
	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public String getEnvType() {
		return envType;
	}

	public void setEnvType(String envType) {
		this.envType = envType;
	}

	public String getBaseURL() {

		//		Switch (this.envType){
		//			case "qa": this.baseURL = "https://public-qa-api.constructiviq.com/"; break;
		//			case "dev":this.baseURL = "https://public-dev-api.constructiviq.com/";break;
		//			case "perf" :this.baseURL = "https://public-perf-api.constructiviq.com/";break;
		//			case "demo":this.baseURL = "https://public-demo-api.constructiviq.com/";break;
		//			case "prod": 	this.baseURL = "https://public-api.constructiviq.com/";break;
		//			default : this.baseURL = "https://public-qa-api.constructiviq.com/";break;

		switch (this.envType) {
		case "qa":
			this.baseURL = "https://public-qa-api.constructiviq.com/";
			break;

		case "dev":
			this.baseURL = "https://public-dev-api.constructiviq.com/";
			break;

		case "perf":
			this.baseURL = "https://public-perf-api.constructiviq.com/";
			break;

		case "demo":
			this.baseURL = "https://public-demo-api.constructiviq.com/";
			break;

		case "prod":
			this.baseURL = "https://public-api.constructiviq.com/";
			break;

		default:
			this.baseURL = "https://public-qa-api.constructiviq.com/";
			break;
		}
		return baseURL;
	}

	@Override
	public String toString() {
		return "InputParameter [envType=" + envType + ", clientId=" + clientId + ", clientSecret=" + clientSecret
				+ ", subscriptionId=" + subscriptionId + ", projectId=" + projectId + ", apiKey=" + apiKey
				+ ", baseURL=" + baseURL + "]";
	}
	
	
}
