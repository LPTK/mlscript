package mlscript.generated;
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DecentModule {
  private DecentModule() {}
  public static class Decent {
    static { DecentModule.$init(); }
    private hkmc2.syntax.descent.Context context;
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> rest;
    public Decent(hkmc2.syntax.descent.Context context$1) {
      this.context = context$1;
      this.rest = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
    }
    private scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> take() {
      scala.Tuple2 head$2 = null;
      head$2 = this.rest.head();
      this.rest = ((scala.collection.immutable.List) (this.rest.tail()));
      return head$2;
    }
    private Boolean boundary() {
      Boolean scrut$3 = null;
      hkmc2.syntax.Stroken scrut$4 = null;
      scrut$3 = this.rest.isEmpty();
      Object match$5 = scrut$3;
      if (MlsRuntime.same(match$5, true)) {
        return true;
      }
      else {
        scrut$4 = this.rest.head()._1();
        Object match$6 = scrut$4;
        if (match$6 instanceof hkmc2.syntax.NEWLINE$) {
          return true;
        }
        else if (match$6 instanceof hkmc2.syntax.COMMA$) {
          return true;
        }
        else {
          return false;
        }
      }
    }
    private scala.collection.immutable.List<hkmc2.syntax.Tree> items(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$7, hkmc2.syntax.descent.Kind grammar$8, Boolean continuations$9) {
      scala.collection.immutable.List saved$10 = null;
      hkmc2.syntax.descent.Items trees$11 = null;
      saved$10 = this.rest;
      this.rest = input$7;
      trees$11 = this.context.items();
      lbl$12: while (true) {
        Boolean scrut$13 = null;
        Boolean scrut$14 = null;
        scala.Tuple2 sep$15 = null;
        hkmc2.syntax.Stroken scrut$16 = null;
        scala.collection.immutable.List inner$17 = null;
        Boolean scrut$18 = null;
        Boolean scrut$19 = null;
        Boolean scrut$20 = null;
        Boolean scrut$21 = null;
        Boolean scrut$22 = null;
        Object tmp$23 = null;
        scala.Option tmp$24 = null;
        hkmc2.syntax.Tree tmp$25 = null;
        scala.Option tmp$26 = null;
        hkmc2.syntax.Tree tmp$27 = null;
        hkmc2.syntax.Tree tmp$28 = null;
        scala.Tuple2 tmp$29 = null;
        hkmc2.syntax.Tree tmp$30 = null;
        hkmc2.syntax.Tree tmp$31 = null;
        scrut$13 = this.rest.isEmpty();
        Object match$32 = scrut$13;
        if (MlsRuntime.same(match$32, false)) {
          scrut$14 = this.boundary();
          Object match$33 = scrut$14;
          if (MlsRuntime.same(match$33, true)) {
            sep$15 = this.take();
            scrut$16 = ((hkmc2.syntax.Stroken) (sep$15._1()));
            Object match$34 = scrut$16;
            if (match$34 instanceof hkmc2.syntax.COMMA$) {
              scrut$19 = this.rest.isEmpty();
              Object match$35 = scrut$19;
              if (MlsRuntime.same(match$35, false)) {
                inner$17 = this.context.indented(this.rest.head()._1());
                scrut$18 = inner$17.isEmpty();
                Object match$36 = scrut$18;
                if (MlsRuntime.same(match$36, false)) {
                  tmp$23 = ((scala.collection.SeqOps) (inner$17)).appendedAll(((scala.collection.IterableOnce) (this.rest.tail())));
                  this.rest = ((scala.collection.immutable.List) (tmp$23));
                  continue lbl$12;
                }
                else {
                  continue lbl$12;
                }
              }
              else {
                continue lbl$12;
              }
            }
            else {
              continue lbl$12;
            }
          }
          else {
            Object match$37 = continuations$9;
            if (MlsRuntime.same(match$37, true)) {
              tmp$24 = GrammarModule.Grammar.interlude.start(this.rest.head()._1());
              scrut$20 = tmp$24.isDefined();
              Object match$38 = scrut$20;
              if (MlsRuntime.same(match$38, true)) {
                tmp$25 = this.parse(GrammarModule.Grammar.interlude, 0);
                trees$11.add(tmp$25);
              }
              else {
                tmp$26 = GrammarModule.Grammar.bare.next(this.rest.head()._1());
                scrut$21 = tmp$26.isDefined();
                Object match$39 = scrut$21;
                if (MlsRuntime.same(match$39, true)) {
                  tmp$27 = this.context.point();
                  tmp$28 = this.climb(tmp$27, grammar$8, 0);
                  trees$11.add(tmp$28);
                }
                else {
                  tmp$29 = this.take();
                  tmp$30 = this.context.expectedArm(tmp$29);
                  trees$11.add(tmp$30);
                }
              }
            }
            else {
              tmp$31 = this.parse(grammar$8, 0);
              trees$11.add(tmp$31);
            }
            scrut$22 = this.boundary();
            Object match$40 = scrut$22;
            if (MlsRuntime.same(match$40, false)) {
              this.context.separated(this.rest);
              lbl$41: while (true) {
                Boolean scrut$42 = null;
                scrut$42 = this.boundary();
                Object match$43 = scrut$42;
                if (MlsRuntime.same(match$43, false)) {
                  MlsRuntime.discard(this.take());
                  continue lbl$41;
                }
                else {
                }
                break;
              }
              continue lbl$12;
            }
            else {
              continue lbl$12;
            }
          }
        }
        else {
        }
        break;
      }
      this.rest = saved$10;
      return trees$11.result();
    }
    private hkmc2.syntax.Tree parse(hkmc2.syntax.descent.Kind grammar$44, Integer power$45) {
      scala.Option choice$46 = null;
      Boolean scrut$47 = null;
      hkmc2.syntax.Tree first$48 = null;
      scala.Tuple2 tmp$49 = null;
      scala.Option tmp$50 = null;
      hkmc2.syntax.descent.Kind tmp$51 = null;
      choice$46 = grammar$44.start(this.rest.head()._1());
      scrut$47 = choice$46.isEmpty();
      Object match$52 = scrut$47;
      if (MlsRuntime.same(match$52, true)) {
        tmp$49 = this.take();
        return this.context.unexpected(tmp$49);
      }
      else {
        tmp$50 = scala.Option.empty();
        first$48 = this.read(((hkmc2.syntax.descent.Production) (choice$46.get())), tmp$50);
        tmp$51 = ((hkmc2.syntax.descent.Production) (choice$46.get())).after(grammar$44);
        return this.climb(first$48, tmp$51, power$45);
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$53, hkmc2.syntax.descent.Kind grammar$54, Integer power$55) {
      hkmc2.syntax.Tree acc$56 = null;
      Boolean more$57 = null;
      acc$56 = first$53;
      more$57 = true;
      lbl$58: while (true) {
        scala.collection.immutable.List at$59 = null;
        hkmc2.syntax.Stroken t$60 = null;
        scala.collection.immutable.List group$61 = null;
        scala.Option choice$62 = null;
        Boolean scrut$63 = null;
        Boolean scrut$64 = null;
        Boolean scrut$65 = null;
        Boolean scrut$66 = null;
        Boolean scrut$67 = null;
        scala.collection.immutable.List lines$68 = null;
        Object scrut$69 = null;
        scala.collection.immutable.List arms$70 = null;
        Boolean scrut$71 = null;
        Boolean scrut$72 = null;
        Boolean scrut$73 = null;
        Object scrut$74 = null;
        scala.collection.immutable.List inner$75 = null;
        Boolean scrut$76 = null;
        Boolean scrut$77 = null;
        Boolean scrut$78 = null;
        scala.collection.immutable.List tmp$79 = null;
        Boolean tmp$80 = null;
        hkmc2.syntax.Tree tmp$81 = null;
        Integer tmp$82 = null;
        hkmc2.syntax.Tree tmp$83 = null;
        Object tmp$84 = null;
        scala.collection.immutable.List tmp$85 = null;
        Integer tmp$86 = null;
        scala.Some tmp$87 = null;
        hkmc2.syntax.Tree tmp$88 = null;
        Object match$89 = more$57;
        if (MlsRuntime.same(match$89, true)) {
          scrut$78 = this.rest.isEmpty();
          Object match$90 = scrut$78;
          if (MlsRuntime.same(match$90, false)) {
            at$59 = this.aligned();
            t$60 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$59.head()))._1()));
            group$61 = this.context.continuation(t$60, GrammarModule.Grammar.bare);
            choice$62 = grammar$54.next(t$60);
            scrut$63 = grammar$54.follows(acc$56, ((scala.Tuple2) (at$59.head())));
            Object match$91 = scrut$63;
            if (MlsRuntime.same(match$91, false)) {
              more$57 = false;
              continue lbl$58;
            }
            else {
              scrut$64 = group$61.isEmpty();
              Object match$92 = scrut$64;
              if (MlsRuntime.same(match$92, false)) {
                scrut$65 = this.extendsAt(group$61, grammar$54, power$55);
                Object match$93 = scrut$65;
                if (MlsRuntime.same(match$93, true)) {
                  scrut$71 = this.continues(grammar$54);
                  Object match$94 = scrut$71;
                  if (MlsRuntime.same(match$94, true)) {
                    tmp$79 = this.context.indented(t$60);
                    scrut$66 = tmp$79.isEmpty();
                    Object match$95 = scrut$66;
                    if (MlsRuntime.same(match$95, false)) {
                      tmp$80 = true;
                    }
                    else {
                      tmp$80 = false;
                    }
                    $03c3$0024x$96: {
                      Object match$97 = tmp$80;
                      if (MlsRuntime.same(match$97, true)) {
                        scrut$67 = this.context.multiple(group$61);
                        Object match$98 = scrut$67;
                        if (MlsRuntime.same(match$98, false)) {
                          tmp$84 = ((scala.collection.SeqOps) (group$61)).appendedAll(((scala.collection.IterableOnce) (at$59.tail())));
                          this.rest = ((scala.collection.immutable.List) (tmp$84));
                          break $03c3$0024x$96;
                        }
                        else {
                        }
                      }
                      this.rest = ((scala.collection.immutable.List) (at$59.tail()));
                      lines$68 = this.context.separateLines(group$61);
                      scrut$69 = MlsRuntime.same(grammar$54, GrammarModule.Grammar.branch);
                      Object match$99 = scrut$69;
                      if (MlsRuntime.same(match$99, true)) {
                        arms$70 = this.items(lines$68, grammar$54, true);
                        tmp$81 = this.context.split(acc$56, arms$70);
                        acc$56 = tmp$81;
                      }
                      else {
                        Object match$100 = tmp$80;
                        if (MlsRuntime.same(match$100, true)) {
                          tmp$82 = power$55;
                        }
                        else {
                          tmp$82 = 0;
                        }
                        tmp$83 = this.chain(acc$56, lines$68, grammar$54, tmp$82);
                        acc$56 = tmp$83;
                      }
                    }
                    continue lbl$58;
                  }
                  else {
                    more$57 = false;
                    continue lbl$58;
                  }
                }
                else {
                  more$57 = false;
                  continue lbl$58;
                }
              }
              else {
                scrut$72 = choice$62.isDefined();
                $03c3$0024x$101: {
                  Object match$102 = scrut$72;
                  if (MlsRuntime.same(match$102, true)) {
                    tmp$86 = ((hkmc2.syntax.descent.Production) (choice$62.get())).leftPower(t$60);
                    scrut$74 = (tmp$86 > power$55);
                    Object match$103 = scrut$74;
                    if (MlsRuntime.same(match$103, true)) {
                      scrut$73 = this.continues(grammar$54);
                      Object match$104 = scrut$73;
                      if (MlsRuntime.same(match$104, true)) {
                        this.rest = at$59;
                        tmp$87 = new scala.Some(acc$56);
                        tmp$88 = this.read(((hkmc2.syntax.descent.Production) (choice$62.get())), tmp$87);
                        acc$56 = tmp$88;
                        break $03c3$0024x$101;
                      }
                      else {
                      }
                    }
                    else {
                    }
                  }
                  inner$75 = this.context.indented(t$60);
                  scrut$76 = inner$75.isEmpty();
                  Object match$105 = scrut$76;
                  if (MlsRuntime.same(match$105, false)) {
                    scrut$77 = this.extendsAt(inner$75, grammar$54, power$55);
                    Object match$106 = scrut$77;
                    if (MlsRuntime.same(match$106, true)) {
                      tmp$85 = this.context.join(inner$75, grammar$54, ((scala.collection.immutable.List) (at$59.tail())));
                      this.rest = tmp$85;
                    }
                    else {
                      more$57 = false;
                    }
                  }
                  else {
                    more$57 = false;
                  }
                }
                continue lbl$58;
              }
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      return acc$56;
    }
    private hkmc2.syntax.Tree chain(hkmc2.syntax.Tree first$107, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> lines$108, hkmc2.syntax.descent.Kind grammar$109, Integer power$110) {
      scala.collection.immutable.List saved$111 = null;
      hkmc2.syntax.Tree acc$112 = null;
      Boolean more$113 = null;
      Object tmp$114 = null;
      saved$111 = this.rest;
      this.rest = lines$108;
      acc$112 = first$107;
      more$113 = true;
      lbl$115: while (true) {
        Boolean scrut$116 = null;
        scala.Tuple2 at$117 = null;
        scala.Option choice$118 = null;
        Boolean scrut$119 = null;
        Boolean scrut$120 = null;
        Object scrut$121 = null;
        hkmc2.syntax.Tree next$122 = null;
        Boolean scrut$123 = null;
        Boolean scrut$124 = null;
        Boolean tmp$125 = null;
        Boolean tmp$126 = null;
        scala.Option tmp$127 = null;
        scala.Tuple2 tmp$128 = null;
        scala.Tuple2 tmp$129 = null;
        Integer tmp$130 = null;
        scala.Some tmp$131 = null;
        hkmc2.syntax.Tree tmp$132 = null;
        scala.Tuple2 tmp$133 = null;
        Object match$134 = more$113;
        if (MlsRuntime.same(match$134, true)) {
          scrut$124 = this.rest.isEmpty();
          Object match$135 = scrut$124;
          if (MlsRuntime.same(match$135, false)) {
            scrut$116 = this.boundary();
            Object match$136 = scrut$116;
            if (MlsRuntime.same(match$136, true)) {
              MlsRuntime.discard(this.take());
              continue lbl$115;
            }
            else {
              at$117 = this.rest.head();
              choice$118 = grammar$109.next(((hkmc2.syntax.Stroken) (at$117._1())));
              Object match$137 = choice$118.isEmpty();
              if (MlsRuntime.same(match$137, false)) {
                scrut$119 = grammar$109.follows(acc$112, at$117);
                Object match$138 = scrut$119;
                if (MlsRuntime.same(match$138, false)) {
                  tmp$126 = true;
                }
                else {
                  tmp$126 = false;
                }
                tmp$125 = tmp$126;
              }
              else {
                tmp$125 = true;
              }
              Object match$139 = tmp$125;
              if (MlsRuntime.same(match$139, true)) {
                tmp$127 = GrammarModule.Grammar.branch.next(((hkmc2.syntax.Stroken) (at$117._1())));
                scrut$120 = tmp$127.isDefined();
                Object match$140 = scrut$120;
                if (MlsRuntime.same(match$140, true)) {
                  tmp$128 = this.take();
                  this.context.weakerArm(tmp$128);
                }
                else {
                  tmp$129 = this.take();
                  this.context.expectedArm(tmp$129);
                }
                lbl$141: while (true) {
                  Boolean scrut$142 = null;
                  scrut$142 = this.boundary();
                  Object match$143 = scrut$142;
                  if (MlsRuntime.same(match$143, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$141;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$115;
              }
              else {
                tmp$130 = ((hkmc2.syntax.descent.Production) (choice$118.get())).leftPower(((hkmc2.syntax.Stroken) (at$117._1())));
                scrut$121 = (tmp$130 > power$110);
                Object match$144 = scrut$121;
                if (MlsRuntime.same(match$144, true)) {
                  tmp$131 = new scala.Some(acc$112);
                  next$122 = this.read(((hkmc2.syntax.descent.Production) (choice$118.get())), tmp$131);
                  tmp$132 = this.climb(next$122, grammar$109, power$110);
                  acc$112 = tmp$132;
                  continue lbl$115;
                }
                else {
                  scrut$123 = this.context.multiple(this.rest);
                  Object match$145 = scrut$123;
                  if (MlsRuntime.same(match$145, true)) {
                    tmp$133 = this.take();
                    this.context.weakerArm(tmp$133);
                    lbl$146: while (true) {
                      Boolean scrut$147 = null;
                      scrut$147 = this.boundary();
                      Object match$148 = scrut$147;
                      if (MlsRuntime.same(match$148, false)) {
                        MlsRuntime.discard(this.take());
                        continue lbl$146;
                      }
                      else {
                      }
                      break;
                    }
                    continue lbl$115;
                  }
                  else {
                    more$113 = false;
                    continue lbl$115;
                  }
                }
              }
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      tmp$114 = ((scala.collection.SeqOps) (this.rest)).appendedAll(saved$111);
      this.rest = ((scala.collection.immutable.List) (tmp$114));
      return acc$112;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$149 = null;
      hkmc2.syntax.Stroken scrut$150 = null;
      scrut$149 = this.rest.isEmpty();
      Object match$151 = scrut$149;
      if (MlsRuntime.same(match$151, false)) {
        scrut$150 = this.rest.head()._1();
        Object match$152 = scrut$150;
        if (match$152 instanceof hkmc2.syntax.NEWLINE$) {
          return ((scala.collection.immutable.List) (this.rest.tail()));
        }
        else {
          return this.rest;
        }
      }
      else {
        return this.rest;
      }
    }
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$153) {
      hkmc2.syntax.Stroken scrut$154 = null;
      hkmc2.syntax.Stroken t$155 = null;
      scala.Option tmp$156 = null;
      scala.Option tmp$157 = null;
      scrut$154 = this.rest.head()._1();
      Object match$158 = scrut$154;
      if (match$158 instanceof hkmc2.syntax.NEWLINE$) {
        t$155 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$156 = grammar$153.start(t$155);
        Object match$159 = tmp$156.isEmpty();
        if (MlsRuntime.same(match$159, true)) {
          tmp$157 = GrammarModule.Grammar.statement.start(t$155);
          return tmp$157.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$160, hkmc2.syntax.descent.Kind grammar$161, Integer power$162) {
      hkmc2.syntax.Stroken t$163 = null;
      scala.Option choice$164 = null;
      Boolean scrut$165 = null;
      Integer tmp$166 = null;
      t$163 = tokens$160.head()._1();
      choice$164 = grammar$161.next(t$163);
      scrut$165 = choice$164.isDefined();
      Object match$167 = scrut$165;
      if (MlsRuntime.same(match$167, true)) {
        tmp$166 = ((hkmc2.syntax.descent.Production) (choice$164.get())).leftPower(t$163);
        return (tmp$166 > power$162);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$168, scala.Option<hkmc2.syntax.Tree> lhs$169) {
      scala.Tuple2 head$170 = null;
      Boolean scrut$171 = null;
      hkmc2.syntax.descent.Parts parts$172 = null;
      Object i$173 = null;
      scala.collection.immutable.List tmp$174 = null;
      scala.collection.immutable.List tmp$175 = null;
      head$170 = this.take();
      scrut$171 = rule$168.inside().isDefined();
      Object match$176 = scrut$171;
      if (MlsRuntime.same(match$176, true)) {
        tmp$174 = this.context.contents(((hkmc2.syntax.Stroken) (head$170._1())));
        tmp$175 = this.items(tmp$174, rule$168.inside().get(), false);
      }
      else {
        tmp$175 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$172 = new hkmc2.syntax.descent.Parts(head$170, lhs$169, tmp$175, rule$168.size());
      i$173 = 0;
      lbl$177: while (true) {
        Object scrut$178 = null;
        hkmc2.syntax.descent.Step step$179 = null;
        Integer p$180 = null;
        Boolean scrut$181 = null;
        Boolean scrut$182 = null;
        Boolean tmp$183 = null;
        hkmc2.syntax.Tree tmp$184 = null;
        Object tmp$185 = null;
        scrut$178 = (((Number) (i$173)).doubleValue() < rule$168.size());
        Object match$186 = scrut$178;
        if (MlsRuntime.same(match$186, true)) {
          step$179 = rule$168.step(((Integer) (i$173)));
          p$180 = rule$168.rightPower(((hkmc2.syntax.Stroken) (head$170._1())), step$179);
          scrut$181 = step$179.marker().isDefined();
          Object match$187 = scrut$181;
          if (MlsRuntime.same(match$187, true)) {
            MlsRuntime.discard(this.clause(step$179, head$170, p$180, parts$172, ((Integer) (i$173))));
          }
          else {
            scrut$182 = step$179.optional();
            Object match$188 = scrut$182;
            if (MlsRuntime.same(match$188, false)) {
              tmp$184 = this.operand(step$179.kind(), p$180, head$170);
              parts$172.put(((Integer) (i$173)), head$170, tmp$184);
            }
            else {
              tmp$183 = this.canStart(step$179.kind());
              Object match$189 = tmp$183;
              if (MlsRuntime.same(match$189, true)) {
                tmp$184 = this.operand(step$179.kind(), p$180, head$170);
                parts$172.put(((Integer) (i$173)), head$170, tmp$184);
              }
              else {
              }
            }
          }
          tmp$185 = MlsRuntime.add(i$173, 1);
          i$173 = tmp$185;
          continue lbl$177;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$168, parts$172);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$190) {
      Boolean scrut$191 = null;
      scala.Option tmp$192 = null;
      scrut$191 = this.boundary();
      Object match$193 = scrut$191;
      if (MlsRuntime.same(match$193, true)) {
        return false;
      }
      else {
        tmp$192 = grammar$190.start(this.rest.head()._1());
        return tmp$192.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$194, Integer power$195, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$196) {
      Boolean scrut$197 = null;
      Boolean scrut$198 = null;
      hkmc2.syntax.Stroken scrut$199 = null;
      Boolean scrut$200 = null;
      scala.Option tmp$201 = null;
      scrut$197 = this.rest.isEmpty();
      Object match$202 = scrut$197;
      if (MlsRuntime.same(match$202, false)) {
        scrut$199 = this.rest.head()._1();
        Object match$203 = scrut$199;
        if (match$203 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$201 = grammar$194.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$198 = tmp$201.isDefined();
          Object match$204 = scrut$198;
          if (MlsRuntime.same(match$204, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$200 = this.boundary();
      Object match$205 = scrut$200;
      if (MlsRuntime.same(match$205, true)) {
        return this.context.expected(grammar$194.name(), this.rest, after$196);
      }
      else {
        return this.parse(grammar$194, power$195);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$206, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$207, Integer power$208, hkmc2.syntax.descent.Parts parts$209, Integer i$210) {
      scala.collection.immutable.List at$211 = null;
      Boolean scrut$212 = null;
      scala.Tuple2 marker$213 = null;
      Boolean scrut$214 = null;
      Boolean scrut$215 = null;
      hkmc2.syntax.Tree tmp$216 = null;
      hkmc2.syntax.Tree tmp$217 = null;
      at$211 = this.aligned();
      scrut$212 = at$211.isEmpty();
      $03c3$0024x$218: {
        Object match$219 = scrut$212;
        if (MlsRuntime.same(match$219, false)) {
          scrut$214 = step$206.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$211.head()))._1())));
          Object match$220 = scrut$214;
          if (MlsRuntime.same(match$220, true)) {
            this.rest = at$211;
            marker$213 = this.take();
            tmp$217 = this.operand(step$206.kind(), power$208, marker$213);
            parts$209.put(i$210, marker$213, tmp$217);
            break $03c3$0024x$218;
          }
          else {
          }
        }
        scrut$215 = step$206.optional();
        Object match$221 = scrut$215;
        if (MlsRuntime.same(match$221, false)) {
          tmp$216 = this.context.missingClause(step$206.marker().get(), at$211, parts$209);
          parts$209.put(i$210, head$207, tmp$216);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$222) {
      return this.items(input$222, GrammarModule.Grammar.statement, false);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$223 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
