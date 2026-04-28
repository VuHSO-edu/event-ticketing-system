package hus.vuhso.vuhsocommon.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class BaseRequest implements Serializable {
}
