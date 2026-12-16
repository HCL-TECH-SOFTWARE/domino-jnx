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
package com.hcl.domino.commons.test;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.hcl.domino.data.NativeItemCoder;
import com.hcl.domino.richtext.records.RecordType.Area;
import com.hcl.domino.richtext.records.RichTextRecord;

public class TestNativeItemCoder implements NativeItemCoder {

  @Override
  public List<Object> decodeItemValue(final byte[] buf, final Area area) {
    throw new UnsupportedOperationException();
  }

  @Override
  public List<String> decodeStringList(final byte[] buf) {
    throw new UnsupportedOperationException();
  }

  @Override
  public byte[] encodeStringList(final List<String> values) {
    throw new UnsupportedOperationException();
  }

  @Override
  public Charset getLmbcsCharset(final LmbcsVariant variant) {
    return StandardCharsets.US_ASCII;
  }

  @Override
  public List<RichTextRecord<?>> readMemoryRecords(final ByteBuffer data, final Area area) {
    throw new UnsupportedOperationException();
  }
}
