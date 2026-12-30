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
    private Boolean unwrapSiblings() {
      scala.collection.immutable.List inner$7 = null;
      Boolean scrut$8 = null;
      Object tmp$9 = null;
      inner$7 = this.context.indented(this.rest.head()._1());
      scrut$8 = inner$7.isEmpty();
      Object match$10 = scrut$8;
      if (MlsRuntime.same(match$10, true)) {
        return false;
      }
      else {
        tmp$9 = ((scala.collection.SeqOps) (inner$7)).appendedAll(((scala.collection.IterableOnce) (this.rest.tail())));
        this.rest = ((scala.collection.immutable.List) (tmp$9));
        return true;
      }
    }
    private scala.collection.immutable.List<hkmc2.syntax.Tree> items(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$11, hkmc2.syntax.descent.Kind grammar$12, Boolean continuations$13, Boolean grouped$14) {
      scala.collection.immutable.List saved$15 = null;
      hkmc2.syntax.descent.Items trees$16 = null;
      saved$15 = this.rest;
      this.rest = input$11;
      trees$16 = this.context.items();
      lbl$17: while (true) {
        Boolean scrut$18 = null;
        Boolean scrut$19 = null;
        scala.Tuple2 sep$20 = null;
        hkmc2.syntax.Stroken scrut$21 = null;
        Boolean scrut$22 = null;
        Boolean scrut$23 = null;
        Boolean scrut$24 = null;
        Boolean scrut$25 = null;
        scala.Option tmp$26 = null;
        hkmc2.syntax.Tree tmp$27 = null;
        scala.Option tmp$28 = null;
        hkmc2.syntax.Tree tmp$29 = null;
        hkmc2.syntax.Tree tmp$30 = null;
        scala.Tuple2 tmp$31 = null;
        hkmc2.syntax.Tree tmp$32 = null;
        hkmc2.syntax.Tree tmp$33 = null;
        Boolean tmp$34 = null;
        scrut$18 = this.rest.isEmpty();
        Object match$35 = scrut$18;
        if (MlsRuntime.same(match$35, false)) {
          scrut$19 = this.boundary();
          Object match$36 = scrut$19;
          if (MlsRuntime.same(match$36, true)) {
            sep$20 = this.take();
            scrut$21 = ((hkmc2.syntax.Stroken) (sep$20._1()));
            Object match$37 = scrut$21;
            if (match$37 instanceof hkmc2.syntax.COMMA$) {
              scrut$22 = this.rest.isEmpty();
              Object match$38 = scrut$22;
              if (MlsRuntime.same(match$38, false)) {
                MlsRuntime.discard(this.unwrapSiblings());
                continue lbl$17;
              }
              else {
                continue lbl$17;
              }
            }
            else {
              continue lbl$17;
            }
          }
          else {
            Object match$39 = continuations$13;
            if (MlsRuntime.same(match$39, true)) {
              tmp$26 = GrammarModule.Grammar.interlude.start(this.rest.head()._1());
              scrut$23 = tmp$26.isDefined();
              Object match$40 = scrut$23;
              if (MlsRuntime.same(match$40, true)) {
                tmp$27 = this.parse(GrammarModule.Grammar.interlude, 0);
                trees$16.add(tmp$27);
              }
              else {
                tmp$28 = GrammarModule.Grammar.bare.next(this.rest.head()._1());
                scrut$24 = tmp$28.isDefined();
                Object match$41 = scrut$24;
                if (MlsRuntime.same(match$41, true)) {
                  tmp$29 = this.context.point();
                  tmp$30 = this.climb(tmp$29, grammar$12, 0);
                  trees$16.add(tmp$30);
                }
                else {
                  tmp$31 = this.take();
                  tmp$32 = this.context.expectedArm(tmp$31);
                  trees$16.add(tmp$32);
                }
              }
            }
            else {
              tmp$33 = this.parse(grammar$12, 0);
              trees$16.add(tmp$33);
            }
            scrut$25 = this.boundary();
            Object match$42 = scrut$25;
            if (MlsRuntime.same(match$42, false)) {
              Object match$43 = grouped$14;
              if (MlsRuntime.same(match$43, true)) {
                tmp$34 = this.unwrapSiblings();
                Object match$44 = tmp$34;
                if (MlsRuntime.same(match$44, false)) {
                  this.context.separated(this.rest);
                  lbl$45: while (true) {
                    Boolean scrut$46 = null;
                    scrut$46 = this.boundary();
                    Object match$47 = scrut$46;
                    if (MlsRuntime.same(match$47, false)) {
                      MlsRuntime.discard(this.take());
                      continue lbl$45;
                    }
                    else {
                    }
                    break;
                  }
                  continue lbl$17;
                }
                else {
                  continue lbl$17;
                }
              }
              else {
                this.context.separated(this.rest);
                lbl$48: while (true) {
                  Boolean scrut$49 = null;
                  scrut$49 = this.boundary();
                  Object match$50 = scrut$49;
                  if (MlsRuntime.same(match$50, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$48;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$17;
              }
            }
            else {
              continue lbl$17;
            }
          }
        }
        else {
        }
        break;
      }
      this.rest = saved$15;
      return trees$16.result();
    }
    private hkmc2.syntax.Tree parse(hkmc2.syntax.descent.Kind grammar$51, Integer power$52) {
      scala.Option choice$53 = null;
      Boolean scrut$54 = null;
      hkmc2.syntax.Tree first$55 = null;
      scala.Tuple2 tmp$56 = null;
      scala.Option tmp$57 = null;
      hkmc2.syntax.descent.Kind tmp$58 = null;
      choice$53 = grammar$51.start(this.rest.head()._1());
      scrut$54 = choice$53.isEmpty();
      Object match$59 = scrut$54;
      if (MlsRuntime.same(match$59, true)) {
        tmp$56 = this.take();
        return this.context.unexpected(tmp$56);
      }
      else {
        tmp$57 = scala.Option.empty();
        first$55 = this.read(((hkmc2.syntax.descent.Production) (choice$53.get())), tmp$57);
        tmp$58 = ((hkmc2.syntax.descent.Production) (choice$53.get())).after(grammar$51);
        return this.climb(first$55, tmp$58, power$52);
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$60, hkmc2.syntax.descent.Kind grammar$61, Integer power$62) {
      hkmc2.syntax.Tree acc$63 = null;
      Boolean more$64 = null;
      acc$63 = first$60;
      more$64 = true;
      lbl$65: while (true) {
        scala.collection.immutable.List at$66 = null;
        hkmc2.syntax.Stroken t$67 = null;
        scala.collection.immutable.List group$68 = null;
        scala.Option choice$69 = null;
        Boolean scrut$70 = null;
        Boolean scrut$71 = null;
        Boolean scrut$72 = null;
        Boolean scrut$73 = null;
        Boolean scrut$74 = null;
        scala.collection.immutable.List lines$75 = null;
        Object scrut$76 = null;
        scala.collection.immutable.List arms$77 = null;
        Boolean scrut$78 = null;
        Boolean scrut$79 = null;
        Boolean scrut$80 = null;
        Object scrut$81 = null;
        scala.collection.immutable.List inner$82 = null;
        Boolean scrut$83 = null;
        Boolean scrut$84 = null;
        Boolean scrut$85 = null;
        scala.collection.immutable.List tmp$86 = null;
        Boolean tmp$87 = null;
        hkmc2.syntax.Tree tmp$88 = null;
        Integer tmp$89 = null;
        hkmc2.syntax.Tree tmp$90 = null;
        Object tmp$91 = null;
        scala.collection.immutable.List tmp$92 = null;
        Integer tmp$93 = null;
        scala.Some tmp$94 = null;
        hkmc2.syntax.Tree tmp$95 = null;
        Object match$96 = more$64;
        if (MlsRuntime.same(match$96, true)) {
          scrut$85 = this.rest.isEmpty();
          Object match$97 = scrut$85;
          if (MlsRuntime.same(match$97, false)) {
            at$66 = this.aligned();
            t$67 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$66.head()))._1()));
            group$68 = this.context.continuation(t$67, GrammarModule.Grammar.bare);
            choice$69 = grammar$61.nextAfter(acc$63, at$66);
            scrut$70 = grammar$61.follows(acc$63, ((scala.Tuple2) (at$66.head())));
            Object match$98 = scrut$70;
            if (MlsRuntime.same(match$98, false)) {
              more$64 = false;
              continue lbl$65;
            }
            else {
              scrut$71 = group$68.isEmpty();
              Object match$99 = scrut$71;
              if (MlsRuntime.same(match$99, false)) {
                scrut$72 = this.extendsAt(acc$63, group$68, grammar$61, power$62);
                Object match$100 = scrut$72;
                if (MlsRuntime.same(match$100, true)) {
                  scrut$78 = this.continues(grammar$61);
                  Object match$101 = scrut$78;
                  if (MlsRuntime.same(match$101, true)) {
                    tmp$86 = this.context.indented(t$67);
                    scrut$73 = tmp$86.isEmpty();
                    Object match$102 = scrut$73;
                    if (MlsRuntime.same(match$102, false)) {
                      tmp$87 = true;
                    }
                    else {
                      tmp$87 = false;
                    }
                    $03c3$0024x$103: {
                      Object match$104 = tmp$87;
                      if (MlsRuntime.same(match$104, true)) {
                        scrut$74 = this.context.multiple(group$68);
                        Object match$105 = scrut$74;
                        if (MlsRuntime.same(match$105, false)) {
                          tmp$91 = ((scala.collection.SeqOps) (group$68)).appendedAll(((scala.collection.IterableOnce) (at$66.tail())));
                          this.rest = ((scala.collection.immutable.List) (tmp$91));
                          break $03c3$0024x$103;
                        }
                        else {
                        }
                      }
                      this.rest = ((scala.collection.immutable.List) (at$66.tail()));
                      lines$75 = this.context.separateLines(group$68);
                      scrut$76 = MlsRuntime.same(grammar$61, GrammarModule.Grammar.branch);
                      Object match$106 = scrut$76;
                      if (MlsRuntime.same(match$106, true)) {
                        arms$77 = this.items(lines$75, grammar$61, true, false);
                        tmp$88 = this.context.split(acc$63, arms$77);
                        acc$63 = tmp$88;
                      }
                      else {
                        Object match$107 = tmp$87;
                        if (MlsRuntime.same(match$107, true)) {
                          tmp$89 = power$62;
                        }
                        else {
                          tmp$89 = 0;
                        }
                        tmp$90 = this.chain(acc$63, lines$75, grammar$61, tmp$89);
                        acc$63 = tmp$90;
                      }
                    }
                    continue lbl$65;
                  }
                  else {
                    more$64 = false;
                    continue lbl$65;
                  }
                }
                else {
                  more$64 = false;
                  continue lbl$65;
                }
              }
              else {
                scrut$79 = choice$69.isDefined();
                $03c3$0024x$108: {
                  Object match$109 = scrut$79;
                  if (MlsRuntime.same(match$109, true)) {
                    tmp$93 = ((hkmc2.syntax.descent.Production) (choice$69.get())).leftPower(t$67);
                    scrut$81 = (tmp$93 > power$62);
                    Object match$110 = scrut$81;
                    if (MlsRuntime.same(match$110, true)) {
                      scrut$80 = this.continues(grammar$61);
                      Object match$111 = scrut$80;
                      if (MlsRuntime.same(match$111, true)) {
                        this.rest = at$66;
                        tmp$94 = new scala.Some(acc$63);
                        tmp$95 = this.read(((hkmc2.syntax.descent.Production) (choice$69.get())), tmp$94);
                        acc$63 = tmp$95;
                        break $03c3$0024x$108;
                      }
                      else {
                      }
                    }
                    else {
                    }
                  }
                  inner$82 = this.context.indented(t$67);
                  scrut$83 = inner$82.isEmpty();
                  Object match$112 = scrut$83;
                  if (MlsRuntime.same(match$112, false)) {
                    scrut$84 = this.extendsAt(acc$63, inner$82, grammar$61, power$62);
                    Object match$113 = scrut$84;
                    if (MlsRuntime.same(match$113, true)) {
                      tmp$92 = this.context.join(inner$82, grammar$61, ((scala.collection.immutable.List) (at$66.tail())));
                      this.rest = tmp$92;
                    }
                    else {
                      more$64 = false;
                    }
                  }
                  else {
                    more$64 = false;
                  }
                }
                continue lbl$65;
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
      return acc$63;
    }
    private hkmc2.syntax.Tree chain(hkmc2.syntax.Tree first$114, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> lines$115, hkmc2.syntax.descent.Kind grammar$116, Integer power$117) {
      scala.collection.immutable.List saved$118 = null;
      hkmc2.syntax.Tree acc$119 = null;
      Boolean more$120 = null;
      Object tmp$121 = null;
      saved$118 = this.rest;
      this.rest = lines$115;
      acc$119 = first$114;
      more$120 = true;
      lbl$122: while (true) {
        Boolean scrut$123 = null;
        scala.Tuple2 at$124 = null;
        scala.Option choice$125 = null;
        Boolean scrut$126 = null;
        Boolean scrut$127 = null;
        Object scrut$128 = null;
        hkmc2.syntax.Tree next$129 = null;
        Boolean scrut$130 = null;
        Boolean scrut$131 = null;
        Boolean tmp$132 = null;
        Boolean tmp$133 = null;
        scala.Option tmp$134 = null;
        scala.Tuple2 tmp$135 = null;
        scala.Tuple2 tmp$136 = null;
        Integer tmp$137 = null;
        scala.Some tmp$138 = null;
        hkmc2.syntax.Tree tmp$139 = null;
        scala.Tuple2 tmp$140 = null;
        Object match$141 = more$120;
        if (MlsRuntime.same(match$141, true)) {
          scrut$131 = this.rest.isEmpty();
          Object match$142 = scrut$131;
          if (MlsRuntime.same(match$142, false)) {
            scrut$123 = this.boundary();
            Object match$143 = scrut$123;
            if (MlsRuntime.same(match$143, true)) {
              MlsRuntime.discard(this.take());
              continue lbl$122;
            }
            else {
              at$124 = this.rest.head();
              choice$125 = grammar$116.nextAfter(acc$119, this.rest);
              Object match$144 = choice$125.isEmpty();
              if (MlsRuntime.same(match$144, false)) {
                scrut$126 = grammar$116.follows(acc$119, at$124);
                Object match$145 = scrut$126;
                if (MlsRuntime.same(match$145, false)) {
                  tmp$133 = true;
                }
                else {
                  tmp$133 = false;
                }
                tmp$132 = tmp$133;
              }
              else {
                tmp$132 = true;
              }
              Object match$146 = tmp$132;
              if (MlsRuntime.same(match$146, true)) {
                tmp$134 = GrammarModule.Grammar.branch.next(((hkmc2.syntax.Stroken) (at$124._1())));
                scrut$127 = tmp$134.isDefined();
                Object match$147 = scrut$127;
                if (MlsRuntime.same(match$147, true)) {
                  tmp$135 = this.take();
                  this.context.weakerArm(tmp$135);
                }
                else {
                  tmp$136 = this.take();
                  this.context.expectedArm(tmp$136);
                }
                lbl$148: while (true) {
                  Boolean scrut$149 = null;
                  scrut$149 = this.boundary();
                  Object match$150 = scrut$149;
                  if (MlsRuntime.same(match$150, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$148;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$122;
              }
              else {
                tmp$137 = ((hkmc2.syntax.descent.Production) (choice$125.get())).leftPower(((hkmc2.syntax.Stroken) (at$124._1())));
                scrut$128 = (tmp$137 > power$117);
                Object match$151 = scrut$128;
                if (MlsRuntime.same(match$151, true)) {
                  tmp$138 = new scala.Some(acc$119);
                  next$129 = this.read(((hkmc2.syntax.descent.Production) (choice$125.get())), tmp$138);
                  tmp$139 = this.climb(next$129, grammar$116, power$117);
                  acc$119 = tmp$139;
                  continue lbl$122;
                }
                else {
                  scrut$130 = this.context.multiple(this.rest);
                  Object match$152 = scrut$130;
                  if (MlsRuntime.same(match$152, true)) {
                    tmp$140 = this.take();
                    this.context.weakerArm(tmp$140);
                    lbl$153: while (true) {
                      Boolean scrut$154 = null;
                      scrut$154 = this.boundary();
                      Object match$155 = scrut$154;
                      if (MlsRuntime.same(match$155, false)) {
                        MlsRuntime.discard(this.take());
                        continue lbl$153;
                      }
                      else {
                      }
                      break;
                    }
                    continue lbl$122;
                  }
                  else {
                    more$120 = false;
                    continue lbl$122;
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
      tmp$121 = ((scala.collection.SeqOps) (this.rest)).appendedAll(saved$118);
      this.rest = ((scala.collection.immutable.List) (tmp$121));
      return acc$119;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$156 = null;
      hkmc2.syntax.Stroken scrut$157 = null;
      scrut$156 = this.rest.isEmpty();
      Object match$158 = scrut$156;
      if (MlsRuntime.same(match$158, false)) {
        scrut$157 = this.rest.head()._1();
        Object match$159 = scrut$157;
        if (match$159 instanceof hkmc2.syntax.NEWLINE$) {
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
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$160) {
      hkmc2.syntax.Stroken scrut$161 = null;
      hkmc2.syntax.Stroken t$162 = null;
      scala.Option tmp$163 = null;
      scala.Option tmp$164 = null;
      scrut$161 = this.rest.head()._1();
      Object match$165 = scrut$161;
      if (match$165 instanceof hkmc2.syntax.NEWLINE$) {
        t$162 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$163 = grammar$160.start(t$162);
        Object match$166 = tmp$163.isEmpty();
        if (MlsRuntime.same(match$166, true)) {
          tmp$164 = GrammarModule.Grammar.statement.start(t$162);
          return tmp$164.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(hkmc2.syntax.Tree acc$167, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$168, hkmc2.syntax.descent.Kind grammar$169, Integer power$170) {
      hkmc2.syntax.Stroken t$171 = null;
      scala.Option choice$172 = null;
      Boolean scrut$173 = null;
      Integer tmp$174 = null;
      t$171 = tokens$168.head()._1();
      choice$172 = grammar$169.nextAfter(acc$167, tokens$168);
      scrut$173 = choice$172.isDefined();
      Object match$175 = scrut$173;
      if (MlsRuntime.same(match$175, true)) {
        tmp$174 = ((hkmc2.syntax.descent.Production) (choice$172.get())).leftPower(t$171);
        return (tmp$174 > power$170);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$176, scala.Option<hkmc2.syntax.Tree> lhs$177) {
      scala.Tuple2 head$178 = null;
      Boolean scrut$179 = null;
      hkmc2.syntax.descent.Parts parts$180 = null;
      Object i$181 = null;
      scala.collection.immutable.List tmp$182 = null;
      scala.collection.immutable.List tmp$183 = null;
      head$178 = this.take();
      scrut$179 = rule$176.inside().isDefined();
      Object match$184 = scrut$179;
      if (MlsRuntime.same(match$184, true)) {
        tmp$182 = this.context.contents(((hkmc2.syntax.Stroken) (head$178._1())));
        tmp$183 = this.items(tmp$182, rule$176.inside().get(), false, true);
      }
      else {
        tmp$183 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$180 = new hkmc2.syntax.descent.Parts(head$178, lhs$177, tmp$183, rule$176.size());
      i$181 = 0;
      lbl$185: while (true) {
        Object scrut$186 = null;
        hkmc2.syntax.descent.Step step$187 = null;
        Integer p$188 = null;
        Boolean scrut$189 = null;
        Boolean scrut$190 = null;
        Boolean tmp$191 = null;
        hkmc2.syntax.Tree tmp$192 = null;
        Object tmp$193 = null;
        scrut$186 = (((Number) (i$181)).doubleValue() < rule$176.size());
        Object match$194 = scrut$186;
        if (MlsRuntime.same(match$194, true)) {
          step$187 = rule$176.step(((Integer) (i$181)));
          p$188 = rule$176.rightPower(((hkmc2.syntax.Stroken) (head$178._1())), step$187);
          scrut$189 = step$187.marker().isDefined();
          Object match$195 = scrut$189;
          if (MlsRuntime.same(match$195, true)) {
            MlsRuntime.discard(this.clause(step$187, head$178, p$188, parts$180, ((Integer) (i$181))));
          }
          else {
            scrut$190 = step$187.optional();
            Object match$196 = scrut$190;
            if (MlsRuntime.same(match$196, false)) {
              tmp$192 = this.operand(step$187.kind(), p$188, head$178);
              parts$180.put(((Integer) (i$181)), head$178, tmp$192);
            }
            else {
              tmp$191 = this.canStart(step$187.kind());
              Object match$197 = tmp$191;
              if (MlsRuntime.same(match$197, true)) {
                tmp$192 = this.operand(step$187.kind(), p$188, head$178);
                parts$180.put(((Integer) (i$181)), head$178, tmp$192);
              }
              else {
              }
            }
          }
          tmp$193 = MlsRuntime.add(i$181, 1);
          i$181 = tmp$193;
          continue lbl$185;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$176, parts$180);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$198) {
      Boolean scrut$199 = null;
      scala.Option tmp$200 = null;
      scrut$199 = this.boundary();
      Object match$201 = scrut$199;
      if (MlsRuntime.same(match$201, true)) {
        return false;
      }
      else {
        tmp$200 = grammar$198.start(this.rest.head()._1());
        return tmp$200.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$202, Integer power$203, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$204) {
      Boolean scrut$205 = null;
      Boolean scrut$206 = null;
      hkmc2.syntax.Stroken scrut$207 = null;
      Boolean scrut$208 = null;
      scala.Option tmp$209 = null;
      scrut$205 = this.rest.isEmpty();
      Object match$210 = scrut$205;
      if (MlsRuntime.same(match$210, false)) {
        scrut$207 = this.rest.head()._1();
        Object match$211 = scrut$207;
        if (match$211 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$209 = grammar$202.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$206 = tmp$209.isDefined();
          Object match$212 = scrut$206;
          if (MlsRuntime.same(match$212, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$208 = this.boundary();
      Object match$213 = scrut$208;
      if (MlsRuntime.same(match$213, true)) {
        return this.context.expected(grammar$202.name(), this.rest, after$204);
      }
      else {
        return this.parse(grammar$202, power$203);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$214, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$215, Integer power$216, hkmc2.syntax.descent.Parts parts$217, Integer i$218) {
      scala.collection.immutable.List at$219 = null;
      Boolean scrut$220 = null;
      scala.Tuple2 marker$221 = null;
      Boolean scrut$222 = null;
      Boolean scrut$223 = null;
      hkmc2.syntax.Tree tmp$224 = null;
      hkmc2.syntax.Tree tmp$225 = null;
      at$219 = this.aligned();
      scrut$220 = at$219.isEmpty();
      $03c3$0024x$226: {
        Object match$227 = scrut$220;
        if (MlsRuntime.same(match$227, false)) {
          scrut$222 = step$214.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$219.head()))._1())));
          Object match$228 = scrut$222;
          if (MlsRuntime.same(match$228, true)) {
            this.rest = at$219;
            marker$221 = this.take();
            tmp$225 = this.operand(step$214.kind(), power$216, marker$221);
            parts$217.put(i$218, marker$221, tmp$225);
            break $03c3$0024x$226;
          }
          else {
          }
        }
        scrut$223 = step$214.optional();
        Object match$229 = scrut$223;
        if (MlsRuntime.same(match$229, false)) {
          tmp$224 = this.context.missingClause(step$214.marker().get(), at$219, parts$217);
          parts$217.put(i$218, head$215, tmp$224);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$230) {
      return this.items(input$230, GrammarModule.Grammar.statement, false, false);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$231 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
