/*
 * ==========================================================================
 * Copyright (C) 2019-2022 HCL America, Inc. ( http://www.hcl.com/ )
 *                            All rights reserved.
 * ==========================================================================
 * Licensed under the  Apache License, Version 2.0  (the "License").  You may
 * not use this file except in compliance with the License.  You may obtain a
 * copy of the License at <http://www.apache.org/licenses/LICENSE-2.0>.
 *
 * Unless  required  by applicable  law or  agreed  to  in writing,  software
 * distributed under the License is distributed on an  "AS IS" BASIS, WITHOUT
 * WARRANTIES OR  CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the  specific language  governing permissions  and limitations
 * under the License.
 * ==========================================================================
 */
package com.hcl.domino.commons.test.richtext;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.hcl.domino.commons.richtext.IDefaultRichTextWriter;
import com.hcl.domino.commons.richtext.RichTextUtil;
import com.hcl.domino.data.Document;
import com.hcl.domino.richtext.RichTextConstants;
import com.hcl.domino.richtext.RichTextWriter;
import com.hcl.domino.richtext.TextStyle;
import com.hcl.domino.richtext.process.GetJavaScriptDataProcessor;
import com.hcl.domino.richtext.records.CDBlobPart;
import com.hcl.domino.richtext.records.CDEvent;
import com.hcl.domino.richtext.records.RichTextRecord;
import com.hcl.domino.richtext.structures.FontStyle;

public class TestRichTextUtil {

  private static class RecordingRichTextWriter implements IDefaultRichTextWriter {
    private final List<RichTextRecord<?>> records = new ArrayList<>();

    @Override
    public RichTextWriter addAttachmentIcon(final String attachmentProgrammaticName, final String filenameToDisplay,
        final String captionText, final FontStyle captionStyle, final CaptionPosition captionPos, final int captionColorRed,
        final int captionColorGreen, final int captionColorBlue, final int resizeToWidth, final int resizeToHeight,
        final Path imagePath, final InputStream imageData) throws IOException {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter addDocLink(final String dbReplicaId, final String viewUnid, final String docUNID, final String comment) {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter addImage(final InputStream imageStream, final int resizeToWidth, final int resizeToHeight) {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter addImage(final Path imagePath, final int resizeToWidth, final int resizeToHeight) {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter addRichText(final Document doc, final String itemName) {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter addRichText(final RichTextWriter rt) {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter addRichTextRecord(final RichTextRecord<?> record) {
      this.records.add(record);
      return this;
    }

    @Override
    public RichTextWriter addText(final String txt, final TextStyle textStyle, final FontStyle fontStyle,
        final boolean createParagraphOnLinebreak) {
      throw new UnsupportedOperationException();
    }

    @Override
    public RichTextWriter appendRecordBuffer(final ByteBuffer recordData) {
      throw new UnsupportedOperationException();
    }

    @Override
    public void close() {
    }

    @Override
    public TextStyle createTextStyle(final String styleName) {
      throw new UnsupportedOperationException();
    }

    @Override
    public void discard() {
    }

    @Override
    public String getItemName() {
      return null;
    }

    @Override
    public Document getParentDocument() {
      return null;
    }

    @Override
    public boolean isEmpty() {
      return this.records.isEmpty();
    }

    List<RichTextRecord<?>> getRecords() {
      return this.records;
    }
  }

  private static String repeatChar(final char c, final int count) {
    final char[] chars = new char[count];
    Arrays.fill(chars, c);
    return new String(chars);
  }

  @Test
  public void testWriteScriptLibraryEvenLength() {
    final String script = repeatChar('a', 4000);
    final RecordingRichTextWriter writer = new RecordingRichTextWriter();
    RichTextUtil.writeScriptLibrary(writer, script, CDEvent.ActionType.JAVASCRIPT);

    final List<RichTextRecord<?>> records = writer.getRecords();
    assertEquals(2, records.size());

    final CDEvent event = (CDEvent) records.get(0);
    assertEquals(4001L, event.getActionLength());

    final CDBlobPart blobPart = (CDBlobPart) records.get(1);
    assertEquals(4002, blobPart.getLength());
    assertEquals(4002, blobPart.getBlobPartData().length);

    final byte[] extracted = GetJavaScriptDataProcessor.instance.apply(records);
    assertEquals(4001, extracted.length);
    assertEquals(script, new String(extracted, 0, extracted.length - 1, StandardCharsets.US_ASCII));
    assertEquals(0, extracted[extracted.length - 1]);
  }

  @Test
  public void testWriteScriptLibraryMultiSegmentEvenLength() {
    final int scriptLen = RichTextConstants.BLOBPART_SIZE_CAP + 4000;
    final String script = repeatChar('c', scriptLen);
    final RecordingRichTextWriter writer = new RecordingRichTextWriter();
    RichTextUtil.writeScriptLibrary(writer, script, CDEvent.ActionType.JAVASCRIPT);

    final List<RichTextRecord<?>> records = writer.getRecords();
    assertEquals(3, records.size());

    final CDEvent event = (CDEvent) records.get(0);
    assertEquals(scriptLen + 1L, event.getActionLength());

    final CDBlobPart part0 = (CDBlobPart) records.get(1);
    assertEquals(RichTextConstants.BLOBPART_SIZE_CAP, part0.getLength());

    final CDBlobPart part1 = (CDBlobPart) records.get(2);
    assertEquals(4002, part1.getLength());
    assertEquals(4002, part1.getBlobPartData().length);

    final byte[] extracted = GetJavaScriptDataProcessor.instance.apply(records);
    assertEquals(scriptLen + 1, extracted.length);
    assertArrayEquals(script.getBytes(StandardCharsets.US_ASCII), Arrays.copyOf(extracted, scriptLen));
    assertEquals(0, extracted[scriptLen]);
  }

  @Test
  public void testWriteScriptLibraryOddLength() {
    final String script = repeatChar('b', 4001);
    final RecordingRichTextWriter writer = new RecordingRichTextWriter();
    RichTextUtil.writeScriptLibrary(writer, script, CDEvent.ActionType.JAVASCRIPT);

    final List<RichTextRecord<?>> records = writer.getRecords();
    assertEquals(2, records.size());

    final CDEvent event = (CDEvent) records.get(0);
    assertEquals(4002L, event.getActionLength());

    final CDBlobPart blobPart = (CDBlobPart) records.get(1);
    assertEquals(4002, blobPart.getLength());
    assertEquals(4002, blobPart.getBlobPartData().length);

    final byte[] extracted = GetJavaScriptDataProcessor.instance.apply(records);
    assertEquals(4002, extracted.length);
    assertEquals(script, new String(extracted, 0, extracted.length - 1, StandardCharsets.US_ASCII));
    assertEquals(0, extracted[extracted.length - 1]);
  }
}
