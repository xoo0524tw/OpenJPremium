package com.jakub.jpremium.common.util;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.Instant;

public class InstantTypeAdapter extends TypeAdapter<Instant> {
   public void write(JsonWriter writer, Instant instant) throws IOException {
      writer.value(instant.getEpochSecond());
   }

   public Instant read(JsonReader reader) throws IOException {
      return Instant.ofEpochSecond(reader.nextLong());
   }
}
